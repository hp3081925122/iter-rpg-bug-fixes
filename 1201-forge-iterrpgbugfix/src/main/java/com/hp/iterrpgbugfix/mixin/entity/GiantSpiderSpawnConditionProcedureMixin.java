package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GiantSpiderSpawnConditionProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复巨型蜘蛛刷怪条件：补和平模式校验并前置廉价条件短路。
 */
@Mixin(value = GiantSpiderSpawnConditionProcedure.class, remap = false)
public abstract class GiantSpiderSpawnConditionProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        cir.setReturnValue(IterEntityAiHelper.checkGiantSpiderSpawn(world, x, y, z));
    }
}