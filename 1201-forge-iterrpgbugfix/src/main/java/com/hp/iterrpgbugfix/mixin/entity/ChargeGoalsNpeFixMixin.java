package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.thirdlife.iterrpg.entity.StarWormEntity;
import net.thirdlife.iterrpg.procedures.StarWormHeadConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 P0（MCR-17）：AirElementalEntity$2、EarthElementalEntity$1、StarWormEntity$1 三个自定义冲锋 Goal
 * 在 start()/tick() 未判 getTarget() != null 导致奇数 tick 目标消失时抛出 NPE 崩服；
 * 并为 StarWormEntity$1#canContinueToUse 补齐头部条件校验。
 */
@Mixin(targets = {
        "net.thirdlife.iterrpg.entity.AirElementalEntity$2",
        "net.thirdlife.iterrpg.entity.EarthElementalEntity$1",
        "net.thirdlife.iterrpg.entity.StarWormEntity$1"
})
public abstract class ChargeGoalsNpeFixMixin extends Goal {

    @Inject(method = "start", at = @At("HEAD"), cancellable = true)
    private void iter$guardStartNullTarget(CallbackInfo ci) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled() && !IterEntityAiHelper.hasAliveTarget(this)) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void iter$guardTickNullTarget(CallbackInfo ci) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled() && !IterEntityAiHelper.hasAliveTarget(this)) {
            ci.cancel();
        }
    }

    @Inject(method = "canContinueToUse", at = @At("RETURN"), cancellable = true)
    private void iter$guardStarWormHeadContinue(CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled() || !Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }
        Mob outer = IterEntityAiHelper.getOuterMob(this);
        if (outer instanceof StarWormEntity && !StarWormHeadConditionProcedure.execute(outer)) {
            cir.setReturnValue(false);
        }
    }
}
