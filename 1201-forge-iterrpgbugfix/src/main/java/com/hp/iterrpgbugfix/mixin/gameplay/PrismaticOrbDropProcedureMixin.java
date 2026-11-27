package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.thirdlife.iterrpg.procedures.PrismaticOrbDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复棱彩法球死亡掉落事件，尊重事件取消与 doMobLoot 规则。
 */
@Mixin(value = PrismaticOrbDropProcedure.class, remap = false)
public abstract class PrismaticOrbDropProcedureMixin {

    @Inject(method = "onEntityDeath", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityDeath(LivingDeathEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handlePrismaticOrbDrop(event);
        ci.cancel();
    }
}
