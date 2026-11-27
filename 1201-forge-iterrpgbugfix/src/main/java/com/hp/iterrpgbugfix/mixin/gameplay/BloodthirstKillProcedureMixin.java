package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.thirdlife.iterrpg.procedures.BloodthirstKillProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复嗜血击杀触发：跳过已取消事件、排除自身与死亡目标，并补齐攻击者归属。
 */
@Mixin(value = BloodthirstKillProcedure.class, remap = false)
public abstract class BloodthirstKillProcedureMixin {

    @Inject(method = "onEntityDeath", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityDeath(LivingDeathEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleBloodthirstKill(event);
        ci.cancel();
    }
}
