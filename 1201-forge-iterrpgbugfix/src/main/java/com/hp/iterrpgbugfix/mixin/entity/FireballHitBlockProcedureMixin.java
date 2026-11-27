package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.FireballHitBlockProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复火球撞击方块过程：仅服务端执行并遵守生物破坏规则保护方块。
 */
@Mixin(value = FireballHitBlockProcedure.class, remap = false)
public abstract class FireballHitBlockProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runFireballHitBlock(world, x, y, z);
        ci.cancel();
    }
}