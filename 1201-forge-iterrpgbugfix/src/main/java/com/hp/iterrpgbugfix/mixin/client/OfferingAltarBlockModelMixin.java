package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.block.entity.OfferingAltarTileEntity;
import net.thirdlife.iterrpg.block.model.OfferingAltarBlockModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-38：缓存供奉祭坛方块 GeckoLib 模型的 3 个 ResourceLocation，消除每帧重复分配。
 */
@Mixin(value = OfferingAltarBlockModel.class, remap = false)
public abstract class OfferingAltarBlockModelMixin {

    @Inject(
            method = "getAnimationResource(Lnet/thirdlife/iterrpg/block/entity/OfferingAltarTileEntity;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheAnimationResource(OfferingAltarTileEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.OFFERING_ALTAR_ANIM);
        }
    }

    @Inject(
            method = "getModelResource(Lnet/thirdlife/iterrpg/block/entity/OfferingAltarTileEntity;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheModelResource(OfferingAltarTileEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.OFFERING_ALTAR_MODEL);
        }
    }

    @Inject(
            method = "getTextureResource(Lnet/thirdlife/iterrpg/block/entity/OfferingAltarTileEntity;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheTextureResource(OfferingAltarTileEntity entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.OFFERING_ALTAR_TEX);
        }
    }
}
