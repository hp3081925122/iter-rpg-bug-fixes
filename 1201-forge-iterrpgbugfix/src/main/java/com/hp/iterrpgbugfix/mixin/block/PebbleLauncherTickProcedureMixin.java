package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.procedures.PebbleLauncherTickProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P0-2 NPE、MCR-10 与 MCR-32：移除卵石发射器 480t 连续 sendBlockUpdated(3)、
 * 修复 spawn 判空外 NPE、删除满血倒扣 5.0 缺陷，并定向查询 PebbleheadEntity.class。
 */
@Mixin(value = PebbleLauncherTickProcedure.class, remap = false)
public abstract class PebbleLauncherTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handlePebbleLauncherTick(world, x, y, z, blockstate);
    }
}
