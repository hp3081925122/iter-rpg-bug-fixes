package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.block.GrimaceTrapBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-09：修正实心金属方块 GrimaceTrapBlock 误返回 propagatesSkylightDown == true 的光照穿透缺陷。
 */
@Mixin(GrimaceTrapBlock.class)
public abstract class GrimaceTrapSkylightMixin {

    @Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$fixGrimaceTrapSkylight(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
