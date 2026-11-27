package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.EtherbarProgressReturnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-39 & MCR-04：消除 EtherBurnoutThreshold <= 0 除零 NaN、将返回值钳制在 [0.0, 83.0] 并采用零堆分配读取玩家变量。
 */
@Mixin(value = EtherbarProgressReturnProcedure.class, remap = false)
public abstract class EtherbarProgressReturnProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterBugFix$safeEtherbarProgress(Entity entity, CallbackInfoReturnable<Double> cir) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        if (entity == null) {
            cir.setReturnValue(0.0);
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(entity);
        double burnout = vars.EtherBurnout;
        double threshold = vars.EtherBurnoutThreshold;
        if (threshold <= 0.0 || !Double.isFinite(threshold) || !Double.isFinite(burnout)) {
            cir.setReturnValue(burnout > 0.0 ? 0.0 : 83.0);
            return;
        }
        double percentage = (1.0 - burnout / threshold) * 83.0;
        double clamped = Math.max(0.0, Math.min(83.0, (double) Math.round(percentage)));
        cir.setReturnValue(clamped);
    }
}
