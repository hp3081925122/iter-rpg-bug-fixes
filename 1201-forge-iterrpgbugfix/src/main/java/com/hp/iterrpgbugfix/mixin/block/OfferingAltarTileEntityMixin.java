package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.thirdlife.iterrpg.block.OfferingAltarBlock;
import net.thirdlife.iterrpg.block.entity.OfferingAltarTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * 修复 MCR-12：阻止 OfferingAltarTileEntity#procedurePredicate 在客户端动画渲染回调中直接调用
 * level.setBlock(..., 3) 修改世界方块状态，避免双端状态永久失步与空指针风险。
 */
@Mixin(value = OfferingAltarTileEntity.class, remap = false)
public abstract class OfferingAltarTileEntityMixin {

    @Unique
    private int iterrpgbugfix$lastPlayedAnimation = 0;

    @Inject(method = "procedurePredicate", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$safeProcedurePredicate(
            AnimationState<?> event,
            CallbackInfoReturnable<PlayState> cir) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        BlockEntity self = (BlockEntity) (Object) this;
        int anim = self.getBlockState().getValue(OfferingAltarBlock.ANIMATION);
        if (anim == 0) {
            this.iterrpgbugfix$lastPlayedAnimation = 0;
            cir.setReturnValue(PlayState.STOP);
            return;
        }
        AnimationController<?> controller = event.getController();
        if (anim != this.iterrpgbugfix$lastPlayedAnimation) {
            this.iterrpgbugfix$lastPlayedAnimation = anim;
            controller.forceAnimationReset();
            controller.setAnimation(RawAnimation.begin().thenPlay(Integer.toString(anim)));
            cir.setReturnValue(PlayState.CONTINUE);
            return;
        }
        cir.setReturnValue(controller.getAnimationState() == AnimationController.State.STOPPED
                ? PlayState.STOP
                : PlayState.CONTINUE);
    }
}
