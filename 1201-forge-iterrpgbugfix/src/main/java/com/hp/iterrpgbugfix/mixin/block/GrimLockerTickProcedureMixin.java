package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GrimLockerTickProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10 与 MCR-11：停止悲叹修复箱每 1t sendBlockUpdated(3) 与无条件 setBlock、
 * 补充燃料前校验槽 2 防止覆写吞物、并以 setDamageValue 替换脆弱的 hurt(-1)。
 */
@Mixin(value = GrimLockerTickProcedure.class, remap = false)
public abstract class GrimLockerTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleGrimLockerTick(world, x, y, z);
    }
}
