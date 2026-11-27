package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 加固 4 个便携背包内部 ItemStackHandler 的 isItemValid，禁止一切便携容器/潜影盒跨类型套娃引发 NBT 膨胀（MCR-06）。
 */
@Mixin(
        targets = {
                "net.thirdlife.iterrpg.item.inventory.CoinPouchInventoryCapability$1",
                "net.thirdlife.iterrpg.item.inventory.MobPlacerInventoryCapability$1",
                "net.thirdlife.iterrpg.item.inventory.NetherBundleInventoryCapability$1",
                "net.thirdlife.iterrpg.item.inventory.SpellBookInventoryCapability$1"
        },
        remap = false
)
public abstract class PortableBagItemHandlerHardeningMixin {
    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$blockNestedContainers(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled() && IterBugFixHelper.isPortableContainerItem(stack)) {
            cir.setReturnValue(false);
        }
    }
}
