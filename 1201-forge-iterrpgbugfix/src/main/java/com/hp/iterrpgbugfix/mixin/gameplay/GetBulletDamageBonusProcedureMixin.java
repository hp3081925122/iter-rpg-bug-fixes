package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.GetBulletDamageBonusProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复子弹伤害加成读取过程，安全判空远程伤害属性防止非玩家实体空指针崩溃。
 */
@Mixin(value = GetBulletDamageBonusProcedure.class, remap = false)
public abstract class GetBulletDamageBonusProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(Entity entity, CallbackInfoReturnable<Double> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterGameplayHelper.handleGetBulletDamageBonus(entity));
    }
}
