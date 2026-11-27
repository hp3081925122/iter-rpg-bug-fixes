package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.block.GoblinSpawnerBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-09：为镂空刷怪笼 GoblinSpawnerBlock 补齐 propagatesSkylightDown 返回 true，
 * 使天光能够正常穿透镂空笼体。
 */
@Mixin(Block.class)
public abstract class BlockSkylightMixin {

    @Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$fixGoblinSpawnerSkylight(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && (Object) this instanceof GoblinSpawnerBlock) {
            cir.setReturnValue(true);
        }
    }
}
