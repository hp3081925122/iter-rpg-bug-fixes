package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.thirdlife.iterrpg.block.GenericDungeonGenBlockBlock;
import net.thirdlife.iterrpg.procedures.GenericDungeonSpawnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复通用地牢触发方块：生成前立即替换为安全天然方块且不再续约 scheduleTick，右键收归服务端。
 */
@Mixin(GenericDungeonGenBlockBlock.class)
public abstract class GenericDungeonGenBlockMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        world.setBlock(pos, pos.getY() < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
        GenericDungeonSpawnProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
        ci.cancel();
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        if (!world.isClientSide()) {
            world.setBlock(pos, pos.getY() < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
            GenericDungeonSpawnProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
        }
        cir.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide()));
    }
}
