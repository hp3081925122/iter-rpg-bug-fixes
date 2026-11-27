package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.BonusDamageApplyProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复额外伤害结算：修正无敌帧清零顺序防止吞掉原版箭矢主伤、补充攻击者归属、判空自定义属性并加防重入锁。
 */
@Mixin(value = BonusDamageApplyProcedure.class, remap = false)
public abstract class BonusDamageApplyProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleBonusDamageApply(event);
        ci.cancel();
    }
}
