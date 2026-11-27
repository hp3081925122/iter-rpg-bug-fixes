package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.Scroll1ConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 Scroll1ConditionProcedure 未校验容器类型导致的跨容器空槽 NPE 与冗余查询。
 */
@Mixin(value = Scroll1ConditionProcedure.class, remap = false)
public abstract class Scroll1ConditionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeScroll1Condition(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.checkArcanistCondition(entity, 1));
    }
}
