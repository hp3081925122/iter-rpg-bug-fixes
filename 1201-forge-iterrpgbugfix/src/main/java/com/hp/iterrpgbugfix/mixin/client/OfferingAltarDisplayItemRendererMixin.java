package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.block.display.OfferingAltarDisplayItem;
import net.thirdlife.iterrpg.block.renderer.OfferingAltarDisplayItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-38：供奉祭坛物品展示渲染器改用 RenderType.entityCutoutNoCull。
 */
@Mixin(value = OfferingAltarDisplayItemRenderer.class, remap = false)
public abstract class OfferingAltarDisplayItemRendererMixin {

    @Inject(
            method = "getRenderType(Lnet/thirdlife/iterrpg/block/display/OfferingAltarDisplayItem;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/MultiBufferSource;F)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$useCutoutRenderType(
            OfferingAltarDisplayItem animatable,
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
