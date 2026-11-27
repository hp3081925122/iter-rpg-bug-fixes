package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.ElementalArmorPassiveOnHitProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复元素甲攻击被动：仅服务端、跳过已取消与无敌目标防白刷血果、修正风套粒子与效果、修复藤蔓判空 NPE 并合并同步。
 */
@Mixin(value = ElementalArmorPassiveOnHitProcedure.class, remap = false)
public abstract class ElementalArmorPassiveOnHitProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleElementalArmorPassiveOnHit(event);
        ci.cancel();
    }
}
