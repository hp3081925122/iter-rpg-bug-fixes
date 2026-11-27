package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.thirdlife.iterrpg.block.GoblinSpawnerBlock;
import net.thirdlife.iterrpg.block.GrimaceTrapBlock;
import net.thirdlife.iterrpg.block.SacredSlabBlock;
import net.thirdlife.iterrpg.block.SacredStairsBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-09：修正 4 个方块错误覆写的 getLightBlock 阻光值：
 * 1. 实心金属块 GrimaceTrapBlock 恢复为 15（满遮光）；
 * 2. 镂空刷怪笼 GoblinSpawnerBlock 修正为 0（消除死黑阴影）；
 * 3. SacredSlabBlock 双层实心状态返回 15、单层半砖返回 1；
 * 4. SacredStairsBlock 恢复与原版木质楼梯一致的阻光值 1。
 */
@Mixin({
        GrimaceTrapBlock.class,
        SacredSlabBlock.class,
        SacredStairsBlock.class,
        GoblinSpawnerBlock.class
})
public abstract class BlockLightOverrideMixin {

    @Inject(method = "getLightBlock", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$fixLightBlock(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CallbackInfoReturnable<Integer> cir) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        Object self = this;
        if (self instanceof GrimaceTrapBlock) {
            cir.setReturnValue(level.getMaxLightLevel());
        } else if (self instanceof GoblinSpawnerBlock) {
            cir.setReturnValue(0);
        } else if (self instanceof SacredSlabBlock) {
            if (state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE) {
                cir.setReturnValue(level.getMaxLightLevel());
            } else {
                cir.setReturnValue(1);
            }
        } else if (self instanceof SacredStairsBlock) {
            cir.setReturnValue(state.isSolidRender(level, pos) ? level.getMaxLightLevel() : 1);
        }
    }
}
