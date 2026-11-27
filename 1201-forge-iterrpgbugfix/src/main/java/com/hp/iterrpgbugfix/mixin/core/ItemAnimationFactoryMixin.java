package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.event.TickEvent;
import net.thirdlife.iterrpg.init.ItemAnimationFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 ItemAnimationFactory 每 tick 无条件深拷贝主副手与客户端裸引崩溃（MCR-38 / MCR-03）。
 */
@Mixin(value = ItemAnimationFactory.class, remap = false)
public abstract class ItemAnimationFactoryMixin {
    @Inject(method = "disableUseAnim", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeDisableUseAnim(String hand, CallbackInfo ci) {
        if (!IterBugFixConfig.isDedicatedServerFixesEnabled() && !IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.disableItemUseAnimSafe(hand);
        ci.cancel();
    }

    @Inject(method = "animatedItems", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$optimizedAnimatedItems(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        IterContainerHelper.handleItemAnimationTick(event);
        ci.cancel();
    }
}
