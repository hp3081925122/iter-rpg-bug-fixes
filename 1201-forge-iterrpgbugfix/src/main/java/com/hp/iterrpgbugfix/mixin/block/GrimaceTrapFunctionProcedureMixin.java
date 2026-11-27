package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GrimaceTrapFunctionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P0-2 NPE、MCR-03、MCR-10 与 MCR-32：将 Grimace 实体 spawn 后的 NBT 写入移入非空保护内、
 * 消除专用服 checkGamemode 崩溃与冷却/激活期每 1t sendBlockUpdated(3) 风暴。
 */
@Mixin(value = GrimaceTrapFunctionProcedure.class, remap = false)
public abstract class GrimaceTrapFunctionProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleGrimaceTrap(world, x, y, z);
    }
}
