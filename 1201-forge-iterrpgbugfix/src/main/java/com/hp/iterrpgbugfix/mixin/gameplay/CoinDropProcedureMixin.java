package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.thirdlife.iterrpg.procedures.CoinDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复击杀生物掉落金币事件，尊重事件取消与 doMobLoot 规则并减少冗余同步。
 */
@Mixin(value = CoinDropProcedure.class, remap = false)
public abstract class CoinDropProcedureMixin {

    @Inject(method = "onEntityDeath", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityDeath(LivingDeathEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleCoinDrop(event);
        ci.cancel();
    }
}
