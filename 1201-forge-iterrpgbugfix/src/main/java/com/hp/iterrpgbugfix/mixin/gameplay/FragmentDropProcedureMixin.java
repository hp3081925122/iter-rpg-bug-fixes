package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.thirdlife.iterrpg.procedures.FragmentDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复元素碎片击杀掉落：尊重事件取消与生物战利品规则并缓存实体标签。
 */
@Mixin(value = FragmentDropProcedure.class, remap = false)
public abstract class FragmentDropProcedureMixin {

    @Inject(method = "onEntityDeath", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityDeath(LivingDeathEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleFragmentDrop(event);
        ci.cancel();
    }
}
