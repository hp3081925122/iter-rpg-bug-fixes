package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GrandSpireSpawnerFunctionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-03、MCR-10 与 MCR-32：消除大型尖塔刷怪笼专用服 checkGamemode 崩溃与冷却/激活期每 1t
 * sendBlockUpdated(3) 风暴，补齐和平模式守卫与定向 Player.class 扫描。
 */
@Mixin(value = GrandSpireSpawnerFunctionProcedure.class, remap = false)
public abstract class GrandSpireSpawnerFunctionProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleSpireSpawner(world, x, y, z, 5.0);
    }
}
