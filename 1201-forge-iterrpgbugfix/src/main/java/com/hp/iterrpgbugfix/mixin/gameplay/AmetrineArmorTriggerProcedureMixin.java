package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.thirdlife.iterrpg.procedures.AmetrineArmorTriggerProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复紫黄晶套受击触发：仅服务端玩家生效、放行无视无敌伤害、加防重入锁与独立冷却，根除非玩家穿戴递归爆栈。
 */
@Mixin(value = AmetrineArmorTriggerProcedure.class, remap = false)
public abstract class AmetrineArmorTriggerProcedureMixin {

    @Inject(method = "onEntityAttacked", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onEntityAttacked(LivingAttackEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleAmetrineArmorTrigger(event);
        ci.cancel();
    }
}
