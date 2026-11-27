package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.entity.WaterElementalEntity;
import net.thirdlife.iterrpg.entity.model.WaterElementalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;

/**
 * 修复 MCR-38：缓存水元素 GeckoLib 模型资源路径，并在 setCustomAnimations 判空 ENTITY_MODEL_DATA。
 */
@Mixin(value = WaterElementalModel.class, remap = false)
public abstract class WaterElementalModelMixin {

    @Inject(method = "getAnimationResource(Lnet/thirdlife/iterrpg/entity/WaterElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheAnimation(WaterElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation cached = IterClientRenderHelper.getCachedGeoEntityAnim(WaterElementalModel.class);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getModelResource(Lnet/thirdlife/iterrpg/entity/WaterElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheModel(WaterElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation cached = IterClientRenderHelper.getCachedGeoEntityModel(WaterElementalModel.class);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getTextureResource(Lnet/thirdlife/iterrpg/entity/WaterElementalEntity;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$cacheTexture(WaterElementalEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        cir.setReturnValue(IterClientRenderHelper.getCachedGeoEntityTexture(entity, WaterElementalModel.class));
    }

    @Inject(method = "setCustomAnimations(Lnet/thirdlife/iterrpg/entity/WaterElementalEntity;JLsoftware/bernie/geckolib/core/animation/AnimationState;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterBugFix$guardEntityModelData(WaterElementalEntity entity, long instanceId, AnimationState<WaterElementalEntity> state, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        if (state == null || state.getData(DataTickets.ENTITY_MODEL_DATA) == null) {
            ci.cancel();
        }
    }
}
