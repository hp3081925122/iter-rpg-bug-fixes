package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SeedBulletHitProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复种子弹命中过程：修复负伤害公式并补齐服务端守卫与弹体清理。
 */
@Mixin(value = SeedBulletHitProcedure.class, remap = false)
public abstract class SeedBulletHitProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, Entity target, Entity proj, Entity shooter, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runStandardBulletHit(world, target, proj, shooter, 0.5, true);
        ci.cancel();
    }
}