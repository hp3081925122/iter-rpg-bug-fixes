package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.MobPlacerGrieverCycleProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为悲痛怪调试循环切换过程补充权限与手持物品校验，防止空手污染 ItemStack.EMPTY。
 */
@Mixin(value = MobPlacerGrieverCycleProcedure.class, remap = false)
public abstract class MobPlacerGrieverCycleProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeGrieverCycle(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeMobPlacerCycle(entity, 3);
        ci.cancel();
    }
}
