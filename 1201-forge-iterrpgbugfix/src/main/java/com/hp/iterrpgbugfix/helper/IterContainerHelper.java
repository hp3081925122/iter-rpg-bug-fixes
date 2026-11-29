package com.hp.iterrpgbugfix.helper;

import com.hp.iterrpgbugfix.IterRpgBugFixMod;
import com.hp.iterrpgbugfix.client.IterClientVarsHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.block.entity.NetherChestBlockEntity;
import net.thirdlife.iterrpg.configuration.IterConfigConfiguration;
import net.thirdlife.iterrpg.enchantment.AttunementEnchantment;
import net.thirdlife.iterrpg.enchantment.AutomaticEnchantment;
import net.thirdlife.iterrpg.enchantment.BlightedBladeEnchantment;
import net.thirdlife.iterrpg.enchantment.DexterityEnchantment;
import net.thirdlife.iterrpg.enchantment.FirepowerEnchantment;
import net.thirdlife.iterrpg.enchantment.RigourEnchantment;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import net.thirdlife.iterrpg.init.IterRpgModAttributes;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.init.IterRpgModParticleTypes;
import net.thirdlife.iterrpg.item.CoinPouchItem;
import net.thirdlife.iterrpg.item.DwarvenHandcannonItem;
import net.thirdlife.iterrpg.item.MobPlacerItem;
import net.thirdlife.iterrpg.item.NetherBundleItem;
import net.thirdlife.iterrpg.item.SpellBookItem;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.ArmorCooldownResetProcedure;
import net.thirdlife.iterrpg.procedures.GoldDisplayStatProcedure;
import net.thirdlife.iterrpg.procedures.StatCalculateProcedure;
import net.thirdlife.iterrpg.procedures.XpDisplayStatProcedure;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.ElementalArmorModeSwitchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.MobPlacerGUIMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SkillIdolGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;

import javax.annotation.Nullable;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 核心框架、变量、容器菜单、便携背包、工作台过程与附魔的统一安全辅助类（位于 mixin 包外）。
 */
public final class IterContainerHelper {
    private static final TagKey<Item> SPELL_SCROLLS_TAG =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_scrolls"));
    private static final TagKey<Item> SPELL_NO_LEVELING_TAG =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_no_leveling"));
    private static final TagKey<Item> SPELLCASTING_FOCUSES_TAG =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcasting_focuses"));
    private static final TagKey<Item> FORGE_BOW_TAG =
            ItemTags.create(new ResourceLocation("forge", "bow"));
    private static final TagKey<Item> FORGE_TOOLS_BOWS_TAG =
            ItemTags.create(new ResourceLocation("forge", "tools/bows"));
    private static final TagKey<Item> FORGE_SWORD_TAG =
            ItemTags.create(new ResourceLocation("forge", "sword"));
    private static final TagKey<Item> FORGE_DAGGER_TAG =
            ItemTags.create(new ResourceLocation("forge", "dagger"));

    private static final ResourceLocation SPELL_ROLL_LOOT_TABLE =
            new ResourceLocation("iter_rpg", "gameplay/spell_roll");

    /** 跨维下界包裹远程打开下界箱时用于向 NetherChestGuiMenu 传递目标方块实体的线程局部槽 */
    private static final ThreadLocal<NetherChestBlockEntity> PENDING_REMOTE_NETHER_CHEST = new ThreadLocal<>();

    private IterContainerHelper() {
    }

    // ==================== 核心启动、任务队列与物品动画工厂 ====================

    public static void registerWorkQueueCleaner(Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue) {
        if (workQueue != null) {
            IterBugFixHelper.clearWorkQueueCallback = workQueue::clear;
        }
    }

    /**
     * 安全消费 IterRpgMod 服务端延时任务队列（MCR-01）：使用 Iterator#remove 并逐任务异常隔离。
     */
    public static void tickWorkQueue(Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue) {
        if (workQueue == null || workQueue.isEmpty()) {
            return;
        }
        List<Runnable> ready = new ArrayList<>();
        Iterator<AbstractMap.SimpleEntry<Runnable, Integer>> it = workQueue.iterator();
        while (it.hasNext()) {
            AbstractMap.SimpleEntry<Runnable, Integer> entry = it.next();
            if (entry == null || entry.getKey() == null) {
                it.remove();
                continue;
            }
            Integer remaining = entry.getValue();
            int next = (remaining == null ? 0 : remaining) - 1;
            if (next <= 0) {
                ready.add(entry.getKey());
                it.remove();
            } else {
                entry.setValue(next);
            }
        }
        for (Runnable task : ready) {
            try {
                task.run();
            } catch (Throwable t) {
                IterRpgBugFixMod.LOGGER.error("Error executing scheduled task in IterRpgMod workQueue", t);
            }
        }
    }

    public static void enqueueComposterRegistration(FMLCommonSetupEvent event) {
        if (event != null) {
            event.enqueueWork(() -> ComposterBlock.COMPOSTABLES.put(IterRpgModItems.TWIFFLE_LUMP.get(), 0.8F));
        }
    }

    public static void enqueueClientCuriosSetup(FMLClientSetupEvent event) {
        if (FMLEnvironment.dist == Dist.CLIENT && event != null) {
            event.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> IterClientVarsHelper::registerCuriosRenderers));
        }
    }

    public static void disableItemUseAnimSafe(String hand) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> IterClientVarsHelper.disableItemUseAnim(hand));
        }
    }

    /**
     * 修复 ItemAnimationFactory（MCR-38 + MCR-03）：
     * 仅在 START 阶段以原始引用检查手持矮人手炮与 hasTag()，彻底消除每秒 80 次无条件深拷贝。
     */
    public static void handleItemAnimationTick(TickEvent.PlayerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.START || event.player == null) {
            return;
        }
        processHandcannonAnim(event.player, event.player.getMainHandItem(), "right");
        processHandcannonAnim(event.player, event.player.getOffhandItem(), "left");
    }

    private static void processHandcannonAnim(Player player, ItemStack stack, String handName) {
        if (stack.isEmpty() || !(stack.getItem() instanceof DwarvenHandcannonItem handcannon) || !stack.hasTag()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        String animation = tag.getString("geckoAnim");
        if (!animation.isEmpty()) {
            tag.putString("geckoAnim", "");
            if (player.level().isClientSide()) {
                handcannon.animationprocedure = animation;
                disableItemUseAnimSafe(handName);
            }
        }
    }

    // ==================== 变量与属性持久化（MCR-04） ====================

    public static void syncPlayerVarsSafe(Entity entity) {
        if (!IterBugFixHelper.isRealServerPlayer(entity)) {
            return;
        }
        entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                .ifPresent(vars -> vars.syncPlayerVariables(entity));
    }

    public static void syncSavedDataOnLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event == null || !IterBugFixHelper.isRealServerPlayer(event.getEntity())) {
            return;
        }
        ServerPlayer sp = (ServerPlayer) event.getEntity();
        SavedData mapData = IterRpgModVariables.MapVariables.get(sp.level());
        SavedData worldData = IterRpgModVariables.WorldVariables.get(sp.level());
        if (mapData != null) {
            IterRpgMod.PACKET_HANDLER.send(
                    PacketDistributor.PLAYER.with(() -> sp),
                    new IterRpgModVariables.SavedDataSyncMessage(0, mapData)
            );
        }
        if (worldData != null) {
            IterRpgMod.PACKET_HANDLER.send(
                    PacketDistributor.PLAYER.with(() -> sp),
                    new IterRpgModVariables.SavedDataSyncMessage(1, worldData)
            );
        }
    }

    public static void syncSavedDataOnDimChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event == null || !IterBugFixHelper.isRealServerPlayer(event.getEntity())) {
            return;
        }
        ServerPlayer sp = (ServerPlayer) event.getEntity();
        SavedData worldData = IterRpgModVariables.WorldVariables.get(sp.level());
        if (worldData != null) {
            IterRpgMod.PACKET_HANDLER.send(
                    PacketDistributor.PLAYER.with(() -> sp),
                    new IterRpgModVariables.SavedDataSyncMessage(1, worldData)
            );
        }
    }

    /**
     * 使用 reviveCaps() + try/finally invalidateCaps() 替代危险的 revive()（MCR-04）。
     */
    public static void clonePlayerVariablesSafe(PlayerEvent.Clone event) {
        if (event == null) {
            return;
        }
        Player originalPlayer = event.getOriginal();
        Player newPlayer = event.getEntity();
        originalPlayer.reviveCaps();
        try {
            originalPlayer.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(original ->
                    newPlayer.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(clone -> {
                        clone.MageStatus = original.MageStatus;
                        clone.ItemManaCapacity = original.ItemManaCapacity;
                        clone.MagicCooldown = original.MagicCooldown;
                        clone.ManabarStyle = original.ManabarStyle;
                        clone.ElementalArmorCooldown = original.ElementalArmorCooldown;
                        clone.MeleeAttackCooldown = original.MeleeAttackCooldown;
                        clone.SetBonusToggle = original.SetBonusToggle;
                        clone.ElementalArmorPassiveCooldown = original.ElementalArmorPassiveCooldown;
                        clone.SelectedSpell = original.SelectedSpell;
                        clone.AetherExhaustion = original.AetherExhaustion;
                        clone.AetherExhaustionThreshold = original.AetherExhaustionThreshold;
                        clone.AetherExhaustionDissipation = original.AetherExhaustionDissipation;
                        clone.MaxMana = original.MaxMana;
                        clone.ManaOverlay = original.ManaOverlay;
                        clone.PlayerCoinAmount = original.PlayerCoinAmount;
                        clone.demon_friendly = original.demon_friendly;
                        clone.EtherBurnoutThreshold = original.EtherBurnoutThreshold;
                        clone.SpellDrop = original.SpellDrop;
                        clone.multiplier_str = original.multiplier_str;
                        clone.multiplier_dex = original.multiplier_dex;
                        clone.multiplier_wis = original.multiplier_wis;
                        clone.multiplier_vit = original.multiplier_vit;
                        clone.experience_str = original.experience_str;
                        clone.experience_dex = original.experience_dex;
                        clone.experience_wis = original.experience_wis;
                        clone.experience_vit = original.experience_vit;
                        clone.levelsave_str = original.levelsave_str;
                        clone.levelsave_dex = original.levelsave_dex;
                        clone.levelsave_wis = original.levelsave_wis;
                        clone.levelsave_vit = original.levelsave_vit;
                        if (!event.isWasDeath()) {
                            clone.SpellItem = original.SpellItem.copy();
                            clone.SpellbookSlot = original.SpellbookSlot;
                            clone.LastDamageDealt = original.LastDamageDealt;
                            clone.LastDamageRecieved = original.LastDamageRecieved;
                            clone.Mana = original.Mana;
                            clone.tradepage = original.tradepage;
                            clone.earth_lure = original.earth_lure;
                            clone.water_lure = original.water_lure;
                            clone.air_lure = original.air_lure;
                            clone.fire_lure = original.fire_lure;
                            clone.void_lure = original.void_lure;
                            clone.DropLuck = original.DropLuck;
                            clone.spellbook = original.spellbook;
                            clone.spellbookslot = original.spellbookslot;
                            clone.CurrentlyTrading = original.CurrentlyTrading;
                            clone.price1 = original.price1;
                            clone.price2 = original.price2;
                            clone.price3 = original.price3;
                            clone.price4 = original.price4;
                            clone.price5 = original.price5;
                            clone.flaps_left = original.flaps_left;
                            clone.RegenTick = original.RegenTick;
                            clone.EtherBurnout = original.EtherBurnout;
                            clone.wandpowerstore = original.wandpowerstore;
                            clone.etherstore = original.etherstore;
                            clone.ElementalArmorAttackPassive = original.ElementalArmorAttackPassive;
                            clone.ElementalArmorAttackPassiveCooldown = original.ElementalArmorAttackPassiveCooldown;
                            clone.statselected = original.statselected;
                        }
                    })
            );
        } finally {
            originalPlayer.invalidateCaps();
        }
    }

    public static void handlePlayerVarsSyncMessage(
            @Nullable IterRpgModVariables.PlayerVariables data,
            Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context context = ctxSupplier.get();
        context.enqueueWork(() -> {
            if (!context.getDirection().getReceptionSide().isServer() && data != null) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> IterClientVarsHelper.applyPlayerVariablesSync(data));
            }
        });
        context.setPacketHandled(true);
    }

    public static IterRpgModVariables.MapVariables getMapVariablesSafe(
            LevelAccessor world,
            IterRpgModVariables.MapVariables clientSide) {
        if (world instanceof ServerLevelAccessor sla) {
            ServerLevel level = sla.getLevel();
            if (level == null) {
                return clientSide;
            }
            MinecraftServer server = level.getServer();
            if (server == null) {
                return clientSide;
            }
            ServerLevel overworld = server.getLevel(Level.OVERWORLD);
            if (overworld == null) {
                return clientSide;
            }
            return overworld.getDataStorage().computeIfAbsent(
                    IterRpgModVariables.MapVariables::load,
                    IterRpgModVariables.MapVariables::new,
                    IterRpgModVariables.MapVariables.DATA_NAME
            );
        }
        return clientSide;
    }

    /**
     * 仅服务端将配置同步进 MapVariables，并在 21 项赋值完毕后只同步一次。
     */
    public static void applyWorldLoadConfig(LevelAccessor world) {
        if (!(world instanceof ServerLevel)) {
            return;
        }
        IterRpgModVariables.MapVariables vars = IterRpgModVariables.MapVariables.get(world);
        vars.config_abyss_quartz = Boolean.TRUE.equals(IterConfigConfiguration.ABYSSQUARTZ.get());
        vars.config_vases = Boolean.TRUE.equals(IterConfigConfiguration.VASES.get());
        vars.config_spider_eggs = Boolean.TRUE.equals(IterConfigConfiguration.SPIDER_EGGS.get());
        vars.config_geodite = Boolean.TRUE.equals(IterConfigConfiguration.GEODITES.get());
        vars.config_spider_catacombs = Boolean.TRUE.equals(IterConfigConfiguration.ARTHROPOD_CATACOMBS.get());
        vars.config_monolith = Boolean.TRUE.equals(IterConfigConfiguration.MONOLITH.get());
        vars.config_shrines = Boolean.TRUE.equals(IterConfigConfiguration.ELEMENTAL_SHRINES.get());
        vars.config_generic_dungeons = Boolean.TRUE.equals(IterConfigConfiguration.GENERIC_DUNGEONS.get());
        vars.config_goblin_camps = Boolean.TRUE.equals(IterConfigConfiguration.GOBLIN_CAMPS.get());
        vars.config_sorrow_spire = Boolean.TRUE.equals(IterConfigConfiguration.SORROW_SPIRE.get());
        vars.config_elementals = Boolean.TRUE.equals(IterConfigConfiguration.ELEMENTALS.get());
        vars.config_giant_spiders = Boolean.TRUE.equals(IterConfigConfiguration.GIANT_SPIDER.get());
        vars.config_axebeaks = Boolean.TRUE.equals(IterConfigConfiguration.AXEBEAKS.get());
        vars.config_ghosts = Boolean.TRUE.equals(IterConfigConfiguration.GHOSTS.get());
        vars.stat_system = Boolean.TRUE.equals(IterConfigConfiguration.STATS.get());
        vars.config_geodrill_time = IterConfigConfiguration.GEODRILL_TIME.get();
        vars.config_goblinspawner_time = IterConfigConfiguration.GOBLIN_SPAWNER_TIME.get();
        vars.config_spelldrop = IterConfigConfiguration.SPELL_DROP.get();
        vars.config_coindrop = IterConfigConfiguration.COIN_DROP.get();
        vars.config_geodedrop = IterConfigConfiguration.GEODE_DROP.get();
        vars.config_flawless_gems = IterConfigConfiguration.FLAWLESS_GEMS.get();
        vars.syncData(world);
    }

    /**
     * 完整持久化全部 13 个自定义玩家属性（补齐 RANGEDDAMAGE / FLATRANGEDDAMAGE / BULLETDAMAGE）并全部判空。
     */
    public static void persistAllPlayerAttributes(PlayerEvent.Clone event) {
        if (event == null) {
            return;
        }
        Player oldP = event.getOriginal();
        Player newP = event.getEntity();
        copyAttributeBase(oldP, newP, IterRpgModAttributes.SPELLCASTINGPOWER);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.SPELLCOOLDOWN);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.ITEMREGENERATION);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.BASEETHERBURNOUTDISSIPATION);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.BASEETHERBURNOUTTHRESHOLD);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.SPELLBURNOUTMULTIPLIER);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.STATSTRENGTH);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.STATWISDOM);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.STATDEXTERITY);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.STATVITALITY);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.RANGEDDAMAGE);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.FLATRANGEDDAMAGE);
        copyAttributeBase(oldP, newP, IterRpgModAttributes.BULLETDAMAGE);
    }

    private static void copyAttributeBase(Player oldP, Player newP, RegistryObject<Attribute> attrObj) {
        if (attrObj == null || !attrObj.isPresent()) {
            return;
        }
        Attribute attr = attrObj.get();
        AttributeInstance oldInst = oldP.getAttribute(attr);
        AttributeInstance newInst = newP.getAttribute(attr);
        if (oldInst != null && newInst != null) {
            newInst.setBaseValue(oldInst.getBaseValue());
        }
    }

    // ==================== 钱币袋事务与防刷（MCR-56 / MCR-04） ====================

    public static int getCoinSlotUnitCost(int slotId) {
        return switch (slotId) {
            case 1 -> 1;
            case 2 -> 4;
            case 3 -> 16;
            default -> 0;
        };
    }

    @Nullable
    public static ItemLike getCoinSlotItem(int slotId) {
        return switch (slotId) {
            case 1 -> IterRpgModItems.COIN.get();
            case 2 -> IterRpgModBlocks.COIN_PILE.get();
            case 3 -> IterRpgModBlocks.COIN_BLOCK.get();
            default -> null;
        };
    }

    public static boolean canTakeCoinSlot(Player player, int slotId) {
        int cost = getCoinSlotUnitCost(slotId);
        if (player == null || cost <= 0) {
            return false;
        }
        return IterBugFixHelper.getPlayerVarsOrDefault(player).PlayerCoinAmount >= cost;
    }

    /**
     * 服务端钱币袋 Tick：吸收槽 0 硬币，并仅在槽位状态与余额不一致时更新槽 1~3。
     */
    public static void coinPouchTickServer(Entity entity) {
        if (!(entity instanceof ServerPlayer sp) || !(sp.containerMenu instanceof CoinPouchGuiMenu menu)) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        if (slots == null) {
            return;
        }
        final boolean[] varsDirty = {false};
        final boolean[] slotsDirty = {false};

        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            Slot inputSlot = slots.get(0);
            if (inputSlot != null && inputSlot.hasItem()) {
                ItemStack inStack = inputSlot.getItem();
                int unitValue = 0;
                if (inStack.is(IterRpgModItems.COIN.get())) {
                    unitValue = 1;
                } else if (inStack.is(IterRpgModBlocks.COIN_PILE.get().asItem())) {
                    unitValue = 4;
                } else if (inStack.is(IterRpgModBlocks.COIN_BLOCK.get().asItem())) {
                    unitValue = 16;
                }
                if (unitValue > 0 && inStack.getCount() > 0) {
                    vars.PlayerCoinAmount += (double) inStack.getCount() * unitValue;
                    inputSlot.set(ItemStack.EMPTY);
                    varsDirty[0] = true;
                    slotsDirty[0] = true;
                }
            }

            if (syncCoinOutputSlotsInternal(slots, vars.PlayerCoinAmount)) {
                slotsDirty[0] = true;
            }

            if (varsDirty[0]) {
                vars.syncPlayerVariables(sp);
            }
        });

        if (slotsDirty[0]) {
            menu.broadcastChanges();
        }
    }

    private static boolean syncCoinOutputSlotsInternal(Map<Integer, Slot> slots, double balance) {
        boolean changed = false;
        changed |= setSlotIfDifferent(slots.get(1), balance >= 1.0 ? new ItemStack(IterRpgModItems.COIN.get(), 1) : ItemStack.EMPTY);
        changed |= setSlotIfDifferent(slots.get(2), balance >= 4.0 ? new ItemStack(IterRpgModBlocks.COIN_PILE.get(), 1) : ItemStack.EMPTY);
        changed |= setSlotIfDifferent(slots.get(3), balance >= 16.0 ? new ItemStack(IterRpgModBlocks.COIN_BLOCK.get(), 1) : ItemStack.EMPTY);
        return changed;
    }

    private static boolean setSlotIfDifferent(@Nullable Slot slot, ItemStack expected) {
        if (slot == null) {
            return false;
        }
        ItemStack current = slot.getItem();
        boolean different = current.isEmpty() != expected.isEmpty()
                || (!expected.isEmpty() && (!ItemStack.isSameItemSameTags(current, expected) || current.getCount() != expected.getCount()));
        if (different) {
            slot.set(expected);
            return true;
        }
        return false;
    }

    /**
     * 关闭钱币袋时清空虚拟输出槽 1~3，防止残留物品序列化进物品 Capability NBT。
     */
    public static void clearCoinPouchVirtualSlots(CoinPouchGuiMenu menu) {
        if (menu == null) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        if (slots == null) {
            return;
        }
        for (int i = 1; i <= 3; i++) {
            Slot slot = slots.get(i);
            if (slot != null && !slot.getItem().isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }
        }
    }

    /**
     * 服务端原子执行钱币袋单次取币扣款并立刻刷新虚拟槽 1~3，杜绝同 tick 连点白嫖。
     */
    public static void handleCoinPouchSingleTake(Player player, CoinPouchGuiMenu menu, int slotId) {
        if (!(player instanceof ServerPlayer sp) || menu == null) {
            return;
        }
        int cost = getCoinSlotUnitCost(slotId);
        if (cost <= 0) {
            return;
        }
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - cost);
            vars.syncPlayerVariables(sp);
            syncCoinOutputSlotsInternal(menu.get(), vars.PlayerCoinAmount);
            menu.broadcastChanges();
        });
    }

    /**
     * 刷新钱币袋虚拟槽 1~3 并广播容器变更。
     */
    public static void refreshCoinPouchSlots(Player player, CoinPouchGuiMenu menu) {
        if (!(player instanceof ServerPlayer sp) || menu == null) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(sp);
        if (syncCoinOutputSlotsInternal(menu.get(), vars.PlayerCoinAmount)) {
            menu.broadcastChanges();
        }
    }

    /**
     * 计算玩家 Shift 批量取币时本次最多可负担的数量（上限 64）。
     */
    public static int computeCoinPouchBulkCount(Player player, int slotId) {
        int cost = getCoinSlotUnitCost(slotId);
        if (player == null || cost <= 0) {
            return 0;
        }
        double balance = IterBugFixHelper.getPlayerVarsOrDefault(player).PlayerCoinAmount;
        long affordable = (long) Math.floor(balance / cost);
        return (int) Math.min(64L, Math.max(0L, affordable));
    }

    /**
     * 构造本次 Shift 批量取币的目标物品栈。
     */
    public static ItemStack createCoinPouchBulkStack(int slotId, int count) {
        ItemLike itemLike = getCoinSlotItem(slotId);
        if (itemLike == null || count <= 0) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(itemLike, count);
    }

    /**
     * 服务端按实际搬运进玩家背包的数量一次性提交钱币袋批量扣款并同步 1 次。
     */
    public static void commitCoinPouchBulkDeduction(Player player, CoinPouchGuiMenu menu, int slotId, int movedCount) {
        if (!(player instanceof ServerPlayer sp) || menu == null) {
            return;
        }
        int cost = getCoinSlotUnitCost(slotId);
        if (cost <= 0) {
            return;
        }
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (movedCount > 0) {
                vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - (double) movedCount * cost);
                vars.syncPlayerVariables(sp);
            }
            syncCoinOutputSlotsInternal(menu.get(), vars.PlayerCoinAmount);
            menu.broadcastChanges();
        });
    }

    /**
     * 兜底加固直接调用的 6 个 Coin*Taken*Procedure：仅服务端、校验余额下限、单次同步。
     */
    public static void executeSafeCoinProcedure(Entity entity, int unitCost, boolean bulk, @Nullable ItemLike itemLike) {
        if (!(entity instanceof ServerPlayer sp) || unitCost <= 0) {
            return;
        }
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (!bulk) {
                if (vars.PlayerCoinAmount < unitCost) {
                    return;
                }
                vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - unitCost);
                vars.syncPlayerVariables(sp);
            } else if (itemLike != null) {
                long maxExtra = (long) Math.floor((vars.PlayerCoinAmount - unitCost) / unitCost);
                int count = (int) Math.min(63L, Math.max(0L, maxExtra));
                if (count <= 0) {
                    return;
                }
                vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - (double) count * unitCost);
                ItemHandlerHelper.giveItemToPlayer(sp, new ItemStack(itemLike, count));
                vars.syncPlayerVariables(sp);
            }
        });
    }

    // ==================== 便携容器打开、锁定、ShareTag 与防套娃（MCR-06） ====================

    public static boolean isLockedPortableSlotClick(
            AbstractContainerMenu menu,
            int slotId,
            int button,
            ClickType clickType,
            Player player,
            Item expectedBagItem) {
        if (menu == null || player == null || expectedBagItem == null) {
            return false;
        }
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        int selectedHotbar = player.getInventory().selected;

        if (clickType == ClickType.SWAP) {
            if (button == selectedHotbar && mainHand.is(expectedBagItem)) {
                return true;
            }
            if (button == 40 && offHand.is(expectedBagItem)) {
                return true;
            }
        }
        if (slotId >= 0 && slotId < menu.slots.size()) {
            Slot slot = menu.slots.get(slotId);
            if (slot != null && slot.container == player.getInventory()) {
                ItemStack stack = slot.getItem();
                if (stack == mainHand && mainHand.is(expectedBagItem)) {
                    return true;
                }
                if (stack == offHand && offHand.is(expectedBagItem)) {
                    return true;
                }
                if (slot.getContainerSlot() == selectedHotbar && mainHand.is(expectedBagItem)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isHoldingPortableItem(Player player, Item expectedItem) {
        if (player == null || !player.isAlive() || expectedItem == null) {
            return false;
        }
        return player.getMainHandItem().is(expectedItem) || player.getOffhandItem().is(expectedItem);
    }

    public static InteractionResultHolder<ItemStack> openPortableBagScreen(
            Item item,
            Level level,
            Player player,
            InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (item instanceof MobPlacerItem) {
            if (!player.hasPermissions(2) || !player.isCreative() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResultHolder.fail(held);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component title = getLocalizedPortableTitle(item);
            byte handByte = (byte) (hand == InteractionHand.MAIN_HAND ? 0 : 1);
            BlockPos pos = player.blockPosition();
            NetworkHooks.openScreen(serverPlayer, new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return title;
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory inventory, Player p) {
                    FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
                    buf.writeBlockPos(pos);
                    buf.writeByte(handByte);
                    if (item instanceof CoinPouchItem) {
                        return new CoinPouchGuiMenu(id, inventory, buf);
                    }
                    if (item instanceof NetherBundleItem) {
                        return new NetherBundleGuiMenu(id, inventory, buf);
                    }
                    if (item instanceof SpellBookItem) {
                        return new SpellbookGuiMenu(id, inventory, buf);
                    }
                    return new MobPlacerGUIMenu(id, inventory, buf);
                }
            }, buf -> {
                buf.writeBlockPos(pos);
                buf.writeByte(handByte);
            });
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }

    private static Component getLocalizedPortableTitle(Item item) {
        if (IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            return Component.translatable(item.getDescriptionId());
        }
        if (item instanceof CoinPouchItem) {
            return Component.literal("Coin Pouch");
        }
        if (item instanceof NetherBundleItem) {
            return Component.literal("Nether Bundle");
        }
        if (item instanceof SpellBookItem) {
            return Component.literal("Spell Book");
        }
        return Component.literal("Mob Placer");
    }

    /**
     * 安全生成 ShareTag：拷贝原始 Tag 后写入 Inventory，不原地污染物品堆。
     */
    public static CompoundTag safeGetShareTag(ItemStack stack) {
        CompoundTag copy = stack.hasTag() && stack.getTag() != null ? stack.getTag().copy() : new CompoundTag();
        stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(cap -> {
            if (cap instanceof ItemStackHandler handler) {
                copy.put("Inventory", handler.serializeNBT());
            }
        });
        return copy;
    }

    /**
     * 安全读取 ShareTag：校验存在 CompoundTag 类型的 Inventory 键，防止铁砧重命名/附魔崩端。
     */
    public static void safeReadShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
        if (nbt != null && nbt.contains("Inventory", Tag.TAG_COMPOUND)) {
            CompoundTag invTag = nbt.getCompound("Inventory");
            stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(cap -> {
                if (cap instanceof ItemStackHandler handler) {
                    handler.deserializeNBT(invTag);
                }
            });
        }
    }

    public static InteractionResult handlePortableUseOn(Item item, UseOnContext context) {
        if (item instanceof NetherBundleItem) {
            Level level = context.getLevel();
            BlockPos clicked = context.getClickedPos();
            if (!level.getBlockState(clicked).is(IterRpgModBlocks.NETHER_CHEST.get())) {
                return InteractionResult.PASS;
            }
            executeNetherBundleLink(level, clicked.getX(), clicked.getY(), clicked.getZ(), context.getPlayer(), context.getItemInHand());
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (item instanceof MobPlacerItem) {
            Player player = context.getPlayer();
            if (player == null || !player.hasPermissions(2) || !player.isCreative()) {
                return InteractionResult.FAIL;
            }
            return null;
        }
        return null;
    }

    // ==================== MobPlacer 鉴权与 NPE 修复（MCR-05 / MCR-23） ====================

    public static boolean isValidMobPlacerOperator(Entity entity) {
        return entity instanceof ServerPlayer sp
                && sp.hasPermissions(2)
                && sp.isCreative()
                && sp.containerMenu instanceof MobPlacerGUIMenu
                && sp.getMainHandItem().is(IterRpgModItems.MOB_PLACER.get());
    }

    public static void executeMobPlacerSpawn(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !isValidMobPlacerOperator(entity)) {
            return;
        }
        ServerPlayer sp = (ServerPlayer) entity;
        ItemStack stack = sp.getMainHandItem();
        if (stack.isEmpty() || !stack.is(IterRpgModItems.MOB_PLACER.get())) {
            return;
        }
        int select = (int) Math.round(IterBugFixHelper.getTagDouble(stack, "select", 0.0));
        String turnInto = mapMobPlacerSelection(select);
        if (turnInto != null) {
            double xcord = IterBugFixHelper.getTagDouble(stack, "xcord", sp.getX());
            double ycord = IterBugFixHelper.getTagDouble(stack, "ycord", sp.getY());
            double zcord = IterBugFixHelper.getTagDouble(stack, "zcord", sp.getZ());
            BlockPos spawnPos = BlockPos.containing(xcord, ycord, zcord);
            if (serverLevel.isLoaded(spawnPos)) {
                Entity spawned = IterRpgModEntities.DEBUG_MOBMORPH.get().spawn(serverLevel, spawnPos, MobSpawnType.MOB_SUMMONED);
                if (spawned != null) {
                    spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
                    spawned.getPersistentData().putString("TurnInto", turnInto);
                }
            }
        }
        sp.closeContainer();
    }

    @Nullable
    private static String mapMobPlacerSelection(int select) {
        return switch (select) {
            case 0 -> "goblin";
            case 1 -> "goblin_warrior";
            case 2 -> "hobgoblin";
            case 3 -> "griever";
            case 4 -> "mournstone";
            case 5 -> "weeper";
            case -1 -> "dungeon_sorrow_spire";
            case -2 -> "dungeon_goblin";
            case -3 -> "dungeon_spider";
            case -4 -> "dungeon_generic";
            case -5 -> "shrine_earth";
            case -6 -> "shrine_water";
            case -7 -> "shrine_air";
            case -8 -> "shrine_fire";
            case -9 -> "shrine_void";
            case -10 -> "monolith";
            default -> null;
        };
    }

    public static void executeMobPlacerCycle(Entity entity, int mode) {
        if (!isValidMobPlacerOperator(entity)) {
            return;
        }
        ServerPlayer sp = (ServerPlayer) entity;
        ItemStack stack = sp.getMainHandItem();
        if (stack.isEmpty() || !stack.is(IterRpgModItems.MOB_PLACER.get())) {
            return;
        }
        double cur = IterBugFixHelper.getTagDouble(stack, "select", 0.0);
        double next;
        if (mode == 1) {
            next = (cur >= 0.0 && cur < 2.0) ? (cur + 1.0) : 0.0;
        } else if (mode == 2) {
            next = (cur > -10.0 && cur <= -1.0) ? (cur - 1.0) : -1.0;
        } else if (mode == 3) {
            next = (cur >= 3.0 && cur < 5.0) ? (cur + 1.0) : 3.0;
        } else {
            return;
        }
        stack.getOrCreateTag().putDouble("select", next);
    }

    // ==================== NetherBundle 与跨维 NetherChest 安全联动 ====================

    public static ItemStack findHeldNetherBundle(Player player) {
        if (player == null) {
            return ItemStack.EMPTY;
        }
        ItemStack main = player.getMainHandItem();
        if (main.is(IterRpgModItems.NETHER_BUNDLE.get())) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.is(IterRpgModItems.NETHER_BUNDLE.get())) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static NetherChestBlockEntity resolveLinkedNetherChest(LevelAccessor world, ItemStack bundle) {
        if (!(world instanceof ServerLevel origLevel) || bundle == null || bundle.isEmpty()
                || !bundle.is(IterRpgModItems.NETHER_BUNDLE.get()) || !bundle.hasTag()) {
            return null;
        }
        CompoundTag tag = bundle.getTag();
        if (tag == null || !tag.contains("linkX") || !tag.contains("linkY") || !tag.contains("linkZ")) {
            return null;
        }
        MinecraftServer server = origLevel.getServer();
        if (server == null) {
            return null;
        }
        ResourceKey<Level> targetDim = Level.OVERWORLD;
        String dimStr = tag.getString("linkDimension");
        if (dimStr != null && !dimStr.isEmpty()) {
            ResourceLocation dimRl = ResourceLocation.tryParse(dimStr);
            if (dimRl != null) {
                targetDim = ResourceKey.create(Registries.DIMENSION, dimRl);
            }
        }
        ServerLevel targetLevel = server.getLevel(targetDim);
        if (targetLevel == null) {
            return null;
        }
        BlockPos targetPos = BlockPos.containing(tag.getDouble("linkX"), tag.getDouble("linkY"), tag.getDouble("linkZ"));
        if (!targetLevel.isLoaded(targetPos)) {
            return null;
        }
        if (!targetLevel.getBlockState(targetPos).is(IterRpgModBlocks.NETHER_CHEST.get())) {
            return null;
        }
        if (targetLevel.getBlockEntity(targetPos) instanceof NetherChestBlockEntity chestBe && !chestBe.isRemoved()) {
            return chestBe;
        }
        return null;
    }

    /**
     * 下界包裹单趟批量传输：使用 ItemHandlerHelper.insertItemStacked 天然校验 NBT 且杜绝 62,000 次 DoS。
     */
    public static void executeNetherBundleTransfer(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof NetherBundleGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        ItemStack bundle = findHeldNetherBundle(sp);
        if (bundle.isEmpty()) {
            return;
        }
        NetherChestBlockEntity chestBe = resolveLinkedNetherChest(world, bundle);
        if (chestBe == null) {
            return;
        }
        IItemHandler bundleHandler = bundle.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        IItemHandler chestHandler = chestBe.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        if (!(bundleHandler instanceof IItemHandlerModifiable modifiableBundle) || chestHandler == null) {
            return;
        }

        boolean changed = false;
        int slots = Math.min(6, modifiableBundle.getSlots());
        for (int i = 0; i < slots; i++) {
            ItemStack inSlot = modifiableBundle.getStackInSlot(i);
            if (inSlot.isEmpty()) {
                continue;
            }
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(chestHandler, inSlot.copy(), false);
            if (remainder.getCount() != inSlot.getCount() || remainder.isEmpty() != inSlot.isEmpty()) {
                modifiableBundle.setStackInSlot(i, remainder);
                changed = true;
            }
        }
        if (changed) {
            chestBe.setChanged();
            menu.broadcastChanges();
        }
    }

    /**
     * 安全远程打开目标维度的下界箱子菜单，不再跨维误触发当前维度方块 .use()。
     */
    public static void executeNetherBundleRemoteOpen(LevelAccessor world, Entity entity, ItemStack bundle) {
        if (!(world instanceof ServerLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (bundle == null || bundle.isEmpty() || !bundle.is(IterRpgModItems.NETHER_BUNDLE.get())) {
            return;
        }
        NetherChestBlockEntity chestBe = resolveLinkedNetherChest(world, bundle);
        if (chestBe == null) {
            return;
        }
        BlockPos targetPos = chestBe.getBlockPos();
        Component title = IterBugFixConfig.isHardcodedLocalizationEnabled()
                ? Component.translatable("block.iter_rpg.nether_chest")
                : Component.literal("Nether Chest");
        NetworkHooks.openScreen(sp, new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return title;
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
                PENDING_REMOTE_NETHER_CHEST.set(chestBe);
                try {
                    return new NetherChestGuiMenu(id, inv, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(targetPos));
                } finally {
                    PENDING_REMOTE_NETHER_CHEST.remove();
                }
            }
        }, targetPos);
        sp.getCooldowns().addCooldown(bundle.getItem(), 25);
    }

    @Nullable
    public static NetherChestBlockEntity pollPendingRemoteNetherChest() {
        return PENDING_REMOTE_NETHER_CHEST.get();
    }

    /**
     * 安全链接下界包裹与下界箱，使用客户端可翻译组件组合输出。
     */
    public static void executeNetherBundleLink(
            LevelAccessor world,
            double x,
            double y,
            double z,
            @Nullable Entity entity,
            ItemStack itemstack) {
        if (entity == null || itemstack == null || itemstack.isEmpty() || !itemstack.is(IterRpgModItems.NETHER_BUNDLE.get())) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!world.getBlockState(pos).is(IterRpgModBlocks.NETHER_CHEST.get())) {
            return;
        }
        if (!world.isClientSide()) {
            CompoundTag tag = itemstack.getOrCreateTag();
            tag.putDouble("linkX", x);
            tag.putDouble("linkY", y);
            tag.putDouble("linkZ", z);
            tag.putString("linkDimension", entity.level().dimension().location().toString());
            if (entity instanceof Player player) {
                String coords = "X:" + Math.round(x - 0.5) + " Y:" + Math.round(y - 0.5) + " Z:" + Math.round(z - 0.5);
                Component msg = Component.translatable("iterpg.nether_bundle.link").append(Component.literal(coords));
                player.displayClientMessage(msg, true);
                player.getCooldowns().addCooldown(itemstack.getItem(), 15);
            }
        }
    }

    // ==================== 虚空之口 / 奥术师台 / 噬魔台 / 祭坛 / 元素甲模式切换 ====================

    public static void executeVoidMaw(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof VoidMawGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        boolean creative = IterBugFixHelper.isCreative(sp);
        if (!creative && sp.experienceLevel < 20) {
            return;
        }
        Slot slot0 = menu.get().get(0);
        if (slot0 == null) {
            return;
        }
        ItemStack stack = slot0.getItem();
        if (stack.isEmpty() || !stack.isDamageableItem() || !stack.hasTag()) {
            return;
        }
        int currentCost = readRepairCost(stack);
        if (currentCost <= 0) {
            return;
        }
        int newCost = (int) Math.round(currentCost / 2.5);
        if (newCost <= 0) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove("RepairCost");
            }
        } else {
            stack.setRepairCost(newCost);
        }
        slot0.setChanged();
        menu.broadcastChanges();

        if (!creative) {
            sp.giveExperienceLevels(-20);
        }

        BlockPos pos = BlockPos.containing(x, y, z);
        SoundEvent enchSound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.enchantment_table.use"));
        serverLevel.playSound(null, pos, enchSound != null ? enchSound : SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        SoundEvent fangSound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack"));
        serverLevel.playSound(null, pos, fangSound != null ? fangSound : SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.BLOCKS, 0.5F, 0.5F);
        serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, x + 0.5, y + 0.5, z + 0.5, 6, 0.25, 0.05, 0.25, 0.05);
    }

    public static boolean checkVoidMawCondition(Entity entity) {
        if (!(entity instanceof Player player) || !(player.containerMenu instanceof VoidMawGuiMenu menu)) {
            return false;
        }
        if (!IterBugFixHelper.isCreative(player) && player.experienceLevel < 20) {
            return false;
        }
        Slot slot0 = menu.get().get(0);
        if (slot0 == null) {
            return false;
        }
        ItemStack stack = slot0.getItem();
        if (stack.isEmpty() || !stack.isDamageableItem() || !stack.hasTag()) {
            return false;
        }
        return readRepairCost(stack) > 0;
    }

    private static int readRepairCost(ItemStack stack) {
        if (!stack.hasTag() || stack.getTag() == null) {
            return 0;
        }
        int base = stack.getBaseRepairCost();
        if (base > 0) {
            return base;
        }
        // 兼容原版旧存档曾用 putDouble 写入的 RepairCost
        CompoundTag tag = stack.getTag();
        if (tag.contains("RepairCost")) {
            return (int) Math.round(tag.getDouble("RepairCost"));
        }
        return 0;
    }

    /**
     * 奥术师台服务端执行逻辑：互斥分支、先抽战利品再扣费、安全进度授予、绝不污染空栈。
     */
    public static void executeArcanistTable(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof ArcanistTableGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        Slot s0 = slots.get(0);
        Slot s1 = slots.get(1);
        Slot s2 = slots.get(2);
        Slot s3 = slots.get(3);
        Slot s4 = slots.get(4);
        if (s0 == null || s1 == null || s2 == null || s3 == null || s4 == null) {
            return;
        }
        if (!s4.getItem().isEmpty() || sp.experienceLevel < 5) {
            return;
        }

        ItemStack initial = s0.getItem();
        ItemStack res1 = s1.getItem();
        ItemStack res2 = s2.getItem();
        ItemStack res3 = s3.getItem();

        if (initial.is(IterRpgModItems.UNIDENTIFIED_SPELL.get())
                && res1.isEmpty() && res2.isEmpty() && res3.isEmpty()) {
            MinecraftServer server = serverLevel.getServer();
            if (server == null) {
                return;
            }
            List<ItemStack> rolled = server.getLootData()
                    .getLootTable(SPELL_ROLL_LOOT_TABLE)
                    .getRandomItems(new LootParams.Builder(serverLevel).create(LootContextParamSets.EMPTY));
            ItemStack chosen = ItemStack.EMPTY;
            for (ItemStack candidate : rolled) {
                if (candidate != null && !candidate.isEmpty()) {
                    chosen = candidate.copy();
                    chosen.setCount(1);
                    break;
                }
            }
            if (chosen.isEmpty()) {
                return;
            }
            sp.giveExperienceLevels(-5);
            s0.remove(1);
            chosen.getOrCreateTag().putDouble("level", serverLevel.getRandom().nextDouble() < 0.2 ? 1.0 : 0.0);
            s4.set(chosen);
            menu.broadcastChanges();
            IterBugFixHelper.safeGrantAdvancement(sp, "iter_rpg:adv_arcane_arts");
        } else if (initial.is(SPELL_SCROLLS_TAG)
                && res1.is(IterRpgModItems.ENCHANTED_PAGE.get())
                && res2.is(IterRpgModItems.INK_BOTTLE.get())
                && res3.is(IterRpgModItems.GIST.get())
                && res3.getCount() >= 3) {
            sp.giveExperienceLevels(-5);
            s1.remove(1);
            s2.remove(1);
            s3.remove(3);
            ItemStack out = initial.copy();
            out.setCount(1);
            out.getOrCreateTag().putDouble("level", 0.0);
            s4.set(out);
            menu.broadcastChanges();
        } else if (initial.is(SPELL_SCROLLS_TAG)
                && !initial.is(SPELL_NO_LEVELING_TAG)
                && !res1.isEmpty()
                && res1.getItem() == initial.getItem()
                && res3.is(IterRpgModItems.GIST.get())
                && res3.getCount() >= 3) {
            double lv0 = IterBugFixHelper.getTagDouble(initial, "level", 0.0);
            double lv1 = IterBugFixHelper.getTagDouble(res1, "level", 0.0);
            if (Double.compare(lv0, lv1) != 0) {
                return;
            }
            boolean validCatalyst = (lv0 == 0.0 && res2.is(Items.LAPIS_LAZULI))
                    || (lv0 == 1.0 && res2.is(Items.DIAMOND))
                    || (lv0 == 2.0 && res2.is(IterRpgModItems.ESSENCE_OF_CREATION.get()));
            if (!validCatalyst) {
                return;
            }
            sp.giveExperienceLevels(-5);
            ItemStack out = initial.copy();
            out.setCount(1);
            out.getOrCreateTag().putDouble("level", lv0 + 1.0);
            s4.set(out);
            s0.remove(1);
            s1.remove(1);
            s2.remove(1);
            s3.remove(3);
            menu.broadcastChanges();
        }
    }

    /**
     * 奥术师台客户端/服务端只读条件判定（无 getOrCreateTag 污染、静态 TagKey、安全槽位判空）：
     * type: 0=Button, 1=Scroll1Empty, 2=SpellCopy, 3=SpellUpgrade, 4=SpellLapis, 5=SpellDiamond, 6=SpellEssence/Eye
     */
    public static boolean checkArcanistCondition(Entity entity, int type) {
        if (!(entity instanceof Player player) || !(player.containerMenu instanceof ArcanistTableGuiMenu menu)) {
            return false;
        }
        Map<Integer, Slot> slots = menu.get();
        Slot s0 = slots.get(0);
        Slot s1 = slots.get(1);
        Slot s2 = slots.get(2);
        Slot s3 = slots.get(3);
        Slot s4 = slots.get(4);
        if (s0 == null || s1 == null || s2 == null || s3 == null || s4 == null) {
            return false;
        }
        ItemStack initial = s0.getItem();
        ItemStack res1 = s1.getItem();
        ItemStack res2 = s2.getItem();
        ItemStack res3 = s3.getItem();
        ItemStack output = s4.getItem();

        if (type == 1) {
            return initial.isEmpty();
        }
        if (type == 2) {
            return initial.is(SPELL_SCROLLS_TAG) && res1.getItem() != initial.getItem();
        }
        if (type == 3) {
            return initial.is(SPELL_SCROLLS_TAG)
                    && res1.getItem() == initial.getItem()
                    && Double.compare(IterBugFixHelper.getTagDouble(initial, "level", 0.0),
                    IterBugFixHelper.getTagDouble(res1, "level", 0.0)) == 0;
        }
        if (type == 4 || type == 5 || type == 6) {
            double expectedLevel = type == 4 ? 0.0 : (type == 5 ? 1.0 : 2.0);
            double lv0 = IterBugFixHelper.getTagDouble(initial, "level", 0.0);
            double lv1 = IterBugFixHelper.getTagDouble(res1, "level", 0.0);
            return initial.is(SPELL_SCROLLS_TAG)
                    && res1.getItem() == initial.getItem()
                    && Double.compare(lv0, lv1) == 0
                    && Double.compare(lv0, expectedLevel) == 0;
        }
        if (!output.isEmpty() || player.experienceLevel < 5) {
            return false;
        }
        if (initial.is(IterRpgModItems.UNIDENTIFIED_SPELL.get())
                && res1.isEmpty() && res2.isEmpty() && res3.isEmpty()) {
            return true;
        }
        if (initial.is(SPELL_SCROLLS_TAG)
                && res1.is(IterRpgModItems.ENCHANTED_PAGE.get())
                && res2.is(IterRpgModItems.INK_BOTTLE.get())
                && res3.is(IterRpgModItems.GIST.get())
                && res3.getCount() >= 3) {
            return true;
        }
        if (initial.is(SPELL_SCROLLS_TAG)
                && !initial.is(SPELL_NO_LEVELING_TAG)
                && !res1.isEmpty()
                && res1.getItem() == initial.getItem()
                && res3.is(IterRpgModItems.GIST.get())
                && res3.getCount() >= 3) {
            double lv0 = IterBugFixHelper.getTagDouble(initial, "level", 0.0);
            double lv1 = IterBugFixHelper.getTagDouble(res1, "level", 0.0);
            if (Double.compare(lv0, lv1) != 0) {
                return false;
            }
            return (lv0 == 0.0 && res2.is(Items.LAPIS_LAZULI))
                    || (lv0 == 1.0 && res2.is(Items.DIAMOND))
                    || (lv0 == 2.0 && res2.is(IterRpgModItems.ESSENCE_OF_CREATION.get()));
        }
        return false;
    }

    /**
     * 噬魔台服务端安全拆附魔：校验菜单、count==1、可损耐久与槽位脏标记同步。
     */
    public static void executeGnawer(Entity entity) {
        if (!(entity instanceof ServerPlayer sp) || !(sp.containerMenu instanceof GnawerGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        Slot s0 = slots.get(0);
        Slot s1 = slots.get(1);
        Slot s2 = slots.get(2);
        if (s0 == null || s1 == null || s2 == null) {
            return;
        }
        ItemStack donor = s0.getItem();
        ItemStack book = s1.getItem();
        ItemStack outSlot = s2.getItem();
        if (donor.isEmpty() || donor.getCount() != 1 || !donor.isEnchanted()
                || !donor.isDamageableItem() || donor.getMaxDamage() <= 0
                || sp.experienceLevel < 5 || !book.is(Items.BOOK) || !outSlot.isEmpty()) {
            return;
        }
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(donor);
        if (enchants.isEmpty()) {
            return;
        }
        Map.Entry<Enchantment, Integer> first = enchants.entrySet().iterator().next();
        ItemStack enchantedBook = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantedBookItem.addEnchantment(enchantedBook, new EnchantmentInstance(first.getKey(), first.getValue()));
        enchants.remove(first.getKey());
        EnchantmentHelper.setEnchantments(enchants, donor);

        book.shrink(1);
        int damage = Math.max(1, donor.getMaxDamage() / 3);
        if (donor.hurt(damage, sp.getRandom(), sp)) {
            donor.shrink(1);
            donor.setDamageValue(0);
        }
        s2.set(enchantedBook);
        s0.setChanged();
        s1.setChanged();
        s2.setChanged();
        menu.broadcastChanges();
        sp.giveExperienceLevels(-5);
    }

    /**
     * 祭坛属性加点服务端校验：验证菜单与合法 statselected 后再扣币扣经验并单次同步。
     */
    public static void executeSkillIdolProceed(Entity entity) {
        if (!(entity instanceof ServerPlayer sp) || !(sp.containerMenu instanceof SkillIdolGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            int selected = (int) Math.round(vars.statselected);
            if (selected < 0 || selected > 3 || Double.compare(vars.statselected, selected) != 0) {
                return;
            }
            double currentLevel = switch (selected) {
                case 0 -> vars.multiplier_vit;
                case 1 -> vars.multiplier_str;
                case 2 -> vars.multiplier_dex;
                default -> vars.multiplier_wis;
            };
            if (currentLevel >= 25.0) {
                return;
            }
            double goldCost = GoldDisplayStatProcedure.execute(sp);
            double xpCost = XpDisplayStatProcedure.execute(sp);
            if (vars.PlayerCoinAmount < goldCost || sp.experienceLevel < xpCost) {
                return;
            }
            vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - goldCost);
            sp.giveExperienceLevels(-((int) xpCost));
            switch (selected) {
                case 0 -> vars.multiplier_vit += 1.0;
                case 1 -> vars.multiplier_str += 1.0;
                case 2 -> vars.multiplier_dex += 1.0;
                case 3 -> vars.multiplier_wis += 1.0;
                default -> {
                }
            }
            vars.syncPlayerVariables(sp);
            StatCalculateProcedure.execute(sp);
        });
    }

    /**
     * 校验玩家是否穿戴全套四件元素护甲。
     */
    public static boolean isWearingFullElementalArmor(Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        return player.getItemBySlot(EquipmentSlot.FEET).is(IterRpgModItems.ELEMENTAL_ARMOR_BOOTS.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(IterRpgModItems.ELEMENTAL_ARMOR_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(IterRpgModItems.ELEMENTAL_ARMOR_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.HEAD).is(IterRpgModItems.ELEMENTAL_ARMOR_HELMET.get());
    }

    /**
     * 安全切换全套元素护甲模式：校验菜单与冷却，延迟回调内复检玩家存活与对应槽位确为元素甲，
     * 杜绝脱甲污染全局 ItemStack.EMPTY，并以 IntTag 写入 CustomModelData。
     */
    public static void executeArmorSwitch(LevelAccessor world, Entity entity, int targetElement) {
        if (!(world instanceof ServerLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof ElementalArmorModeSwitchGuiMenu menu) || !menu.stillValid(sp)) {
            return;
        }
        if (!isWearingFullElementalArmor(sp)) {
            return;
        }
        ItemStack feet = sp.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = sp.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = sp.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = sp.getItemBySlot(EquipmentSlot.HEAD);

        if (IterBugFixHelper.getTagDouble(chest, "switchcooldown", 0.0) >= 1.0) {
            return;
        }
        double targetDouble = (double) targetElement;
        boolean needsChange = Double.compare(IterBugFixHelper.getTagDouble(feet, "element", 0.0), targetDouble) != 0
                || Double.compare(IterBugFixHelper.getTagDouble(legs, "element", 0.0), targetDouble) != 0
                || Double.compare(IterBugFixHelper.getTagDouble(chest, "element", 0.0), targetDouble) != 0
                || Double.compare(IterBugFixHelper.getTagDouble(head, "element", 0.0), targetDouble) != 0;
        if (!needsChange) {
            return;
        }

        chest.getOrCreateTag().putDouble("switchcooldown", 100.0);
        ArmorCooldownResetProcedure.execute(sp);
        sp.closeContainer();

        SimpleParticleType particle = getElementSigilParticle(targetElement);
        scheduleArmorPieceSwitch(sp, EquipmentSlot.FEET, IterRpgModItems.ELEMENTAL_ARMOR_BOOTS.get(), targetElement, particle, 0.0, 4);
        scheduleArmorPieceSwitch(sp, EquipmentSlot.LEGS, IterRpgModItems.ELEMENTAL_ARMOR_LEGGINGS.get(), targetElement, particle, 0.6, 8);
        scheduleArmorPieceSwitch(sp, EquipmentSlot.CHEST, IterRpgModItems.ELEMENTAL_ARMOR_CHESTPLATE.get(), targetElement, particle, 1.2, 12);
        scheduleArmorPieceSwitch(sp, EquipmentSlot.HEAD, IterRpgModItems.ELEMENTAL_ARMOR_HELMET.get(), targetElement, particle, 1.8, 16);
    }

    private static SimpleParticleType getElementSigilParticle(int element) {
        return switch (element) {
            case 1 -> IterRpgModParticleTypes.WATER_SIGIL.get();
            case 2 -> IterRpgModParticleTypes.AIR_SIGIL.get();
            case 3 -> IterRpgModParticleTypes.FIRE_SIGIL.get();
            case 4 -> IterRpgModParticleTypes.VOID_SIGIL.get();
            default -> IterRpgModParticleTypes.EARTH_SIGIL.get();
        };
    }

    private static void scheduleArmorPieceSwitch(
            ServerPlayer sp,
            EquipmentSlot slot,
            Item expectedArmorItem,
            int targetElement,
            SimpleParticleType particle,
            double yOffset,
            int delayTicks) {
        IterRpgMod.queueServerWork(delayTicks, () -> {
            if (!sp.isAlive() || sp.isRemoved() || sp.hasDisconnected()) {
                return;
            }
            ItemStack current = sp.getItemBySlot(slot);
            if (current.isEmpty() || !current.is(expectedArmorItem)) {
                return;
            }
            CompoundTag tag = current.getOrCreateTag();
            tag.putDouble("element", targetElement);
            tag.putInt("CustomModelData", targetElement);
            ServerLevel level = sp.serverLevel();
            level.sendParticles(particle, sp.getX(), sp.getY() + yOffset, sp.getZ(), 8, 0.25, 0.1, 0.25, 0.025);
        });
    }

    // ==================== 6 个自定义附魔兼容判定（静态 TagKey 零分配） ====================

    public static boolean canEnchantCustom(Enchantment enchantment, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (enchantment instanceof FirepowerEnchantment) {
            return stack.is(IterRpgModItems.DWARVEN_HANDCANNON.get());
        }
        if (enchantment instanceof AttunementEnchantment
                || enchantment instanceof DexterityEnchantment
                || enchantment instanceof RigourEnchantment) {
            return stack.is(SPELLCASTING_FOCUSES_TAG);
        }
        if (enchantment instanceof AutomaticEnchantment) {
            return stack.is(Items.BOW)
                    || stack.getItem() instanceof BowItem
                    || stack.is(IterRpgModItems.DRIFTBOW.get())
                    || stack.is(IterRpgModItems.FIRESTARTER.get())
                    || stack.is(IterRpgModItems.BLOODBRANCH.get())
                    || stack.is(IterRpgModItems.RECURVE_BOW.get())
                    || stack.is(IterRpgModItems.SACRED_BOW.get())
                    || stack.is(FORGE_BOW_TAG)
                    || stack.is(FORGE_TOOLS_BOWS_TAG);
        }
        if (enchantment instanceof BlightedBladeEnchantment) {
            return stack.getItem() instanceof SwordItem
                    || stack.is(FORGE_SWORD_TAG)
                    || stack.is(FORGE_DAGGER_TAG);
        }
        return false;
    }

    // ==================== 矮人画廊命令判空修复 ====================

    public static void executeDwarfGallery(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        double profession = 1.0;
        double zpos = 9.0;
        for (int index0 = 0; index0 < 5; index0++) {
            double ypos = 0.0;
            double color = 1.0;
            for (int index1 = 0; index1 < 4; index1++) {
                double xpos = -16.0;
                double beard = 1.0;
                for (int index2 = 0; index2 < 4; index2++) {
                    double hair = 1.0;
                    for (int index3 = 0; index3 < 4; index3++) {
                        Entity spawned = IterRpgModEntities.DWARF.get().spawn(
                                serverLevel,
                                BlockPos.containing(x + xpos, y + ypos, z + zpos),
                                MobSpawnType.MOB_SUMMONED
                        );
                        if (spawned != null) {
                            spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
                            if (spawned instanceof Mob mob) {
                                mob.setNoAi(true);
                            }
                            if (spawned instanceof DwarfEntity dwarf) {
                                dwarf.getEntityData().set(DwarfEntity.DATA_color, (int) color);
                                dwarf.getEntityData().set(DwarfEntity.DATA_hair, (int) hair);
                                dwarf.getEntityData().set(DwarfEntity.DATA_beard, (int) beard);
                                dwarf.getEntityData().set(DwarfEntity.DATA_profession, (int) profession);
                            }
                            spawned.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(x + xpos, y + ypos + 1.25, z + zpos + 2.0));
                        }
                        xpos += 2.0;
                        hair++;
                    }
                    beard++;
                }
                color++;
                ypos += 2.0;
            }
            profession++;
            zpos -= 4.0;
        }
    }

    // ==================== 方块容器战利品表玩家上下文解包（MCR-63） ====================

    /**
     * 在服务端容器菜单构造完成后，以当前非旁观者 ServerPlayer 上下文显式解包
     * RandomizableContainerBlockEntity 的战利品表，防止后续槽位同步触发 unpackLootTable(null)
     * 导致玩家与幸运上下文丢失。
     */
    public static void unpackContainerLootForPlayer(
            @Nullable Level world,
            @Nullable BlockEntity boundBlockEntity,
            int x,
            int y,
            int z,
            @Nullable Player player) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()) {
            return;
        }
        BlockEntity target = boundBlockEntity;
        if (target == null && world != null && !world.isClientSide()) {
            BlockPos pos = new BlockPos(x, y, z);
            if (world.isLoaded(pos)) {
                target = world.getBlockEntity(pos);
            }
        }
        if (target instanceof RandomizableContainerBlockEntity rcbe
                && !rcbe.isRemoved()
                && rcbe.getLevel() != null) {
            rcbe.unpackLootTable(serverPlayer);
        }
    }
}
