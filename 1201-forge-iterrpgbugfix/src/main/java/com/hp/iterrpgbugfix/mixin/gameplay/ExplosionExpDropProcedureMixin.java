package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ExplosionExpDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复爆炸破坏矿石时的经验球生成数量与数值随机截断问题。
 */
@Mixin(value = ExplosionExpDropProcedure.class, remap = false)
public abstract class ExplosionExpDropProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(
        LevelAccessor world,
        double x,
        double y,
        double z,
        CallbackInfo ci
    ) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleExplosionExpDrop(world, x, y, z);
        ci.cancel();
    }
}
