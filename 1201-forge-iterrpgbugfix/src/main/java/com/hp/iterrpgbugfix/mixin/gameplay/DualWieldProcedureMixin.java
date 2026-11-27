package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.DualWieldProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 取消无实际逻辑的空转双持攻击事件监听，降低战斗事件开销。
 */
@Mixin(value = DualWieldProcedure.class, remap = false)
public abstract class DualWieldProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            ci.cancel();
        }
    }
}
