package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.procedures.MonolithDoorActivateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10：将独石碑门 11³ × 5 次冗余方块查询合并为单次 getBlockState + MutableBlockPos + 短路退出，
 * 全部 setBlock 与 destroyBlock 仅在服务端执行。
 */
@Mixin(value = MonolithDoorActivateProcedure.class, remap = false)
public abstract class MonolithDoorActivateProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleMonolithDoorActivate(world, x, y, z, blockstate);
    }
}
