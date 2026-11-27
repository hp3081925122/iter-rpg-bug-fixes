package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.WindSpearHitBlockProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复风矛撞击方块过程：服务端粒子与弹体清理。
 */
@Mixin(value = WindSpearHitBlockProcedure.class, remap = false)
public abstract class WindSpearHitBlockProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, Entity proj, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runWindSpearHitBlock(world, proj);
        ci.cancel();
    }
}