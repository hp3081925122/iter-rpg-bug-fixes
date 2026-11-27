package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.procedures.TwiffleGrowProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 TwiffleGrowProcedure L114 误将 nutrients - 20 写入 growprogress 的笔误，
 * 补齐服务端守卫、合并为单次 setBlock 并移除纯内部 NBT 的 sendBlockUpdated(3)。
 */
@Mixin(value = TwiffleGrowProcedure.class, remap = false)
public abstract class TwiffleGrowProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleTwiffleGrow(world, x, y, z, blockstate);
    }
}
