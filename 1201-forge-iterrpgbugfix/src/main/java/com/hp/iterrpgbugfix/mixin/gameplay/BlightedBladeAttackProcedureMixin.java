package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.BlightedBladeAttackProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复凋零之刃攻击附带效果：仅服务端执行并跳过已取消或被拦截的攻击事件。
 */
@Mixin(value = BlightedBladeAttackProcedure.class, remap = false)
public abstract class BlightedBladeAttackProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleBlightedBladeAttack(event);
        ci.cancel();
    }
}
