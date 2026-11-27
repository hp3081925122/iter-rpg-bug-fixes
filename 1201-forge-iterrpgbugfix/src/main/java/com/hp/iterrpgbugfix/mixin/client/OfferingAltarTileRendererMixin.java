package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.block.entity.OfferingAltarTileEntity;
import net.thirdlife.iterrpg.block.renderer.OfferingAltarTileRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-38：供奉祭坛方块实体渲染器改用 RenderType.entityCutoutNoCull。
 */
@Mixin(value = OfferingAltarTileRenderer.class, remap = false)
public abstract class OfferingAltarTileRendererMixin {

    @Inject(
            method = "getRenderType(Lnet/thirdlife/iterrpg/block/entity/OfferingAltarTileEntity;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/MultiBufferSource;F)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$useCutoutRenderType(
            OfferingAltarTileEntity animatable,
            ResourceLocation texture,
            MultiBufferSource bufferSource,
            float partialTick,
            CallbackInfoReturnable<RenderType> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation resolved = texture != null ? texture : IterClientRenderHelper.OFFERING_ALTAR_TEX;
        cir.setReturnValue(RenderType.entityCutoutNoCull(resolved));
    }
}
