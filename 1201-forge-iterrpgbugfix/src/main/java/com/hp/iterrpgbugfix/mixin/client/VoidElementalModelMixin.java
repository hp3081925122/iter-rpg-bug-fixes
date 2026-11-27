package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.entity.VoidElementalEntity;
import net.thirdlife.iterrpg.entity.model.VoidElementalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;

/**
 * 修复 MCR-38：缓存虚空元素 GeckoLib 模型资源路径，并在 setCustomAnimations 判空 ENTITY_MODEL_DATA。
 */
@Mixin(value = VoidElementalModel.class, remap = false)
public abstract class VoidElementalModelMixin {

    @Inject(method = "getAnimationResource(Lnet/thirdlife/iterrpg/entity/VoidElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheAnimation(VoidElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation cached = IterClientRenderHelper.getCachedGeoEntityAnim(VoidElementalModel.class);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getModelResource(Lnet/thirdlife/iterrpg/entity/VoidElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheModel(VoidElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation cached = IterClientRenderHelper.getCachedGeoEntityModel(VoidElementalModel.class);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getTextureResource(Lnet/thirdlife/iterrpg/entity/VoidElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheTexture(VoidElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        cir.setReturnValue(IterClientRenderHelper.getCachedGeoEntityTexture(entity, VoidElementalModel.class));
    }

    @Inject(method = "setCustomAnimations(Lnet/thirdlife/iterrpg/entity/VoidElementalEntity;JLsoftware/bernie/geckolib/core/animation/AnimationState;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$guardEntityModelData(VoidElementalEntity entity, long instanceId, AnimationState<VoidElementalEntity> state, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        if (state == null || state.getData(DataTickets.ENTITY_MODEL_DATA) == null) {
            ci.cancel();
        }
    }
}
