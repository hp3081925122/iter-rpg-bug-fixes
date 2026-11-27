package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.thirdlife.iterrpg.item.inventory.CoinPouchInventoryCapability;
import net.thirdlife.iterrpg.item.inventory.MobPlacerInventoryCapability;
import net.thirdlife.iterrpg.item.inventory.NetherBundleInventoryCapability;
import net.thirdlife.iterrpg.item.inventory.SpellBookInventoryCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 禁用 4 个便携背包 Capability 中错标 Dist.CLIENT 且在服务端线程直接访问 Minecraft.getInstance() 的丢弃监听器（MCR-06），
 * 已由主模组在服务端正确处理 ItemTossEvent；require = 0 兼容物理专用服 @OnlyIn 剥离。
 */
@Mixin(
        value = {
                CoinPouchInventoryCapability.class,
                MobPlacerInventoryCapability.class,
                NetherBundleInventoryCapability.class,
                SpellBookInventoryCapability.class
        },
        remap = false
)
public abstract class PortableBagCapabilitiesHardeningMixin {
    @Inject(method = "onItemDropped", at = @At("HEAD"), cancellable = true, require = 0)
    private static void iterrpgbugfix$disableBrokenClientTossHandler(ItemTossEvent event, CallbackInfo ci) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled() || IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            ci.cancel();
        }
    }
}
