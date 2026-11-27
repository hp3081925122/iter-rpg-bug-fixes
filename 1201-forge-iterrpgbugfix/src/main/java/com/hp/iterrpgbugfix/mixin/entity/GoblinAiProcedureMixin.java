package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GoblinAiProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复哥布林 AI：服务端守卫、收缩范围扫描并安全处理仇恨与逃跑。
 */
@Mixin(value = GoblinAiProcedure.class, remap = false)
public abstract class GoblinAiProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runGoblinAi(world, x, y, z, entity);
        ci.cancel();
    }
}