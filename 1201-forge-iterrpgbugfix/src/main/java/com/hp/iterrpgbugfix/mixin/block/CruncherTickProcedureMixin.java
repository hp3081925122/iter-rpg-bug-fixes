package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.procedures.CruncherTickProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10：碎岩机停止未通红石闲置 sendBlockUpdated(3)、修正写反的 bitetimer 判断、
 * 改用原生 destroyBlock(true) 保护容器掉落物、允许 0 硬度方块并仅服务端运行。
 */
@Mixin(value = CruncherTickProcedure.class, remap = false)
public abstract class CruncherTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleCruncherTick(world, x, y, z, blockstate);
    }
}
