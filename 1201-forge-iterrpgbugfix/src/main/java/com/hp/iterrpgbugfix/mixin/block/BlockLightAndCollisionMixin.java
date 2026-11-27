package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.thirdlife.iterrpg.block.SacredButtonBlock;
import net.thirdlife.iterrpg.block.SacredPressurePlateBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-09：为 SacredButtonBlock 与 SacredPressurePlateBlock 补齐无碰撞属性、活塞破坏反应及空碰撞箱，
 * 避免按钮与压力板阻挡玩家行走、弹射物与箭矢。
 */
@Mixin(BlockBehaviour.class)
public abstract class BlockLightAndCollisionMixin {

    @Shadow
    @Mutable
    @Final
    protected boolean hasCollision;

    @Shadow
    @Final
    protected BlockBehaviour.Properties properties;

    @Unique
    private static boolean iterrpgbugfix$isMissingNoCollision(Object block) {
        return block instanceof SacredButtonBlock || block instanceof SacredPressurePlateBlock;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void iterrpgbugfix$fixNoCollisionProperties(BlockBehaviour.Properties props, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        if (iterrpgbugfix$isMissingNoCollision(this)) {
            this.hasCollision = false;
            this.properties.noCollission().pushReaction(PushReaction.DESTROY);
        }
    }

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$fixEmptyCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context,
            CallbackInfoReturnable<VoxelShape> cir) {
        if (IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && iterrpgbugfix$isMissingNoCollision(this)) {
            cir.setReturnValue(Shapes.empty());
        }
    }
}
