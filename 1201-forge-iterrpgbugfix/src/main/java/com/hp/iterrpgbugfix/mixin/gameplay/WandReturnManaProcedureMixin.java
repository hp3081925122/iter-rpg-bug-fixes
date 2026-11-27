package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.WandReturnManaProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复魔杖耗蓝倍率计算：将 Rigour 整数除法 / 15 改为浮点 / 15.0 并下限钳制，复活 Rigour I~III 附魔效果。
 */
@Mixin(value = WandReturnManaProcedure.class, remap = false)
public abstract class WandReturnManaProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, CallbackInfoReturnable<Double> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterGameplayHelper.handleWandReturnMana(entity));
    }
}
