package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.InfestedHivestoneBreakProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-03 与 MCR-54：消除虫蚀巢石破坏时的专用服 checkGamemode 崩溃与内联随机循环条件，
 * 并补齐精准采集保护与和平模式守卫。
 */
@Mixin(value = InfestedHivestoneBreakProcedure.class, remap = false)
public abstract class InfestedHivestoneBreakProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleInfestedHivestoneBreak(world, x, y, z, entity);
    }
}
