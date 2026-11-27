package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.CalibratedLensRegisterDealtProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复校准透镜伤害记录：删除过早 return 逻辑使受击方与攻击方均能正常统计伤害。
 */
@Mixin(value = CalibratedLensRegisterDealtProcedure.class, remap = false)
public abstract class CalibratedLensRegisterDealtProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleCalibratedLensRegisterDealt(event);
        ci.cancel();
    }
}
