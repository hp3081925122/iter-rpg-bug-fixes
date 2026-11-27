package com.hp.iterrpgbugfix;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import com.hp.iterrpgbugfix.network.IterBugFixNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.thirdlife.iterrpg.item.CoinPouchItem;
import net.thirdlife.iterrpg.item.MobPlacerItem;
import net.thirdlife.iterrpg.item.NetherBundleItem;
import net.thirdlife.iterrpg.item.SpellBookItem;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.MobPlacerGUIMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;

/**
 * Iter RPG Bug Fixes 主入口模组类。
 */
@Mod(IterRpgBugFixMod.MOD_ID)
public final class IterRpgBugFixMod {
    public static final String MOD_ID = "iterrpgbugfix";
    public static final Logger LOGGER = LogManager.getLogger(IterRpgBugFixMod.class);

    public IterRpgBugFixMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, IterBugFixConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, IterBugFixConfig.CLIENT_SPEC);

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onCommonSetup);
        modBus.addListener(this::onAddPackFinders);

        MinecraftForge.EVENT_BUS.addListener(this::onServerStopped);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerRespawn);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerChangedDimension);
        MinecraftForge.EVENT_BUS.addListener(this::onItemToss);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(IterBugFixNetwork::register);
    }

    /**
     * 注册 Pack.Position.TOP 内置客户端覆盖资源包，确保 1.20.1 Forge 下模型/纹理/语言与交易池资源优先覆盖原模组（MCR-44）。
     */
    private void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        var containerOpt = ModList.get().getModContainerById(MOD_ID);
        if (containerOpt.isEmpty()) {
            return;
        }
        Path packPath = containerOpt.get().getModInfo().getOwningFile().getFile()
                .findResource("resourcepacks/iterrpgbugfix_overrides");
        Pack pack = Pack.readMetaAndCreate(
                MOD_ID + ":client_overrides",
                Component.literal("Iter RPG Bug Fixes Overrides"),
                true,
                id -> new PathPackResources(id, packPath, true),
                PackType.CLIENT_RESOURCES,
                Pack.Position.TOP,
                PackSource.BUILT_IN
        );
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
        }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        if (IterBugFixConfig.isCoreAndVariablesEnabled()) {
            Runnable cb = IterBugFixHelper.clearWorkQueueCallback;
            if (cb != null) {
                cb.run();
            }
            Runnable cacheCb = IterBugFixHelper.clearCachesCallback;
            if (cacheCb != null) {
                cacheCb.run();
            }
        }
    }

    /**
     * 修复 27 枚 Curios 宝石戒指与四维属性在重登/重生/切维后 addTransientModifier 蒸发丢失问题。
     */
    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            IterBugFixHelper.recalculatePlayerStatsAndRings(event.getEntity());
        }
    }

    private void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            IterBugFixHelper.recalculatePlayerStatsAndRings(event.getEntity());
        }
    }

    private void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            IterBugFixHelper.recalculatePlayerStatsAndRings(event.getEntity());
        }
    }

    /**
     * 修复 MCR-06：在服务端正确监听 ItemTossEvent，丢弃正在打开的便携容器时立即关闭对应菜单，
     * 替代原版错标 Dist.CLIENT 且在服务端线程直接访问 Minecraft.getInstance() 的脆弱实现。
     */
    private void onItemToss(ItemTossEvent event) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(event.getPlayer() instanceof ServerPlayer sp)) {
            return;
        }
        Item dropped = event.getEntity().getItem().getItem();
        if ((dropped instanceof CoinPouchItem && sp.containerMenu instanceof CoinPouchGuiMenu)
                || (dropped instanceof NetherBundleItem && sp.containerMenu instanceof NetherBundleGuiMenu)
                || (dropped instanceof SpellBookItem && sp.containerMenu instanceof SpellbookGuiMenu)
                || (dropped instanceof MobPlacerItem && sp.containerMenu instanceof MobPlacerGUIMenu)) {
            sp.closeContainer();
        }
    }
}
