package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.thirdlife.iterrpg.item.DwarvenHandcannonItem;
import net.thirdlife.iterrpg.item.renderer.DwarvenHandcannonItemRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

import java.util.Set;

/**
 * 修复 MCR-38：加固矮人手炮渲染器（防 transformType/player 空指针、防非 PlayerRenderer 强转崩端、恢复手臂姿态、修复切回 Buffer 丢失与改用 entityCutoutNoCull）。
 */
@Mixin(value = DwarvenHandcannonItemRenderer.class, remap = false)
public abstract class DwarvenHandcannonItemRendererMixin extends GeoItemRenderer<DwarvenHandcannonItem> {

    @Shadow(remap = false)
    protected MultiBufferSource currentBuffer;

    @Shadow(remap = false)
    public ItemDisplayContext transformType;

    @Shadow(remap = false)
    protected DwarvenHandcannonItem animatable;

    @Shadow(remap = false)
    @Final
    private Set<String> hiddenBones;

    protected DwarvenHandcannonItemRendererMixin(GeoModel<DwarvenHandcannonItem> model) {
        super(model);
    }

    @Inject(
            method = "getRenderType(Lnet/thirdlife/iterrpg/item/DwarvenHandcannonItem;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/MultiBufferSource;F)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$useCutoutRenderType(
            DwarvenHandcannonItem animatable,
            ResourceLocation texture,
            MultiBufferSource bufferSource,
            float partialTick,
            CallbackInfoReturnable<RenderType> cir) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ResourceLocation resolved = texture != null ? texture : IterClientRenderHelper.DWARVEN_HANDCANNON_TEX;
        cir.setReturnValue(RenderType.entityCutoutNoCull(resolved));
    }

    @Inject(
            method = "renderRecursively(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/thirdlife/iterrpg/item/DwarvenHandcannonItem;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lnet/minecraft/client/renderer/RenderType;Lnet/minecraft/client/renderer/MultiBufferSource;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZFIIFFFF)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$safeRenderRecursively(
            PoseStack stack,
            DwarvenHandcannonItem animatable,
            GeoBone bone,
            RenderType type,
            MultiBufferSource buffer,
            VertexConsumer bufferIn,
            boolean isReRender,
            float partialTick,
            int packedLightIn,
            int packedOverlayIn,
            float red,
            float green,
            float blue,
            float alpha,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            return;
        }
        ci.cancel();

        String name = bone.getName();
        boolean renderingArms = false;
        if (!"left".equals(name) && !"right".equals(name)) {
            bone.setHidden(this.hiddenBones.contains(name));
        } else {
            bone.setHidden(true);
            renderingArms = true;
        }

        VertexConsumer effectiveBuffer = bufferIn;
        if (renderingArms && this.transformType != null && this.transformType.firstPerson()) {
            MultiBufferSource activeSource = this.currentBuffer != null ? this.currentBuffer : buffer;
            IterClientRenderHelper.renderHandcannonArmSafely(name, bone, stack, activeSource, packedLightIn);
            if (activeSource != null) {
                RenderType weaponType = type != null
                        ? type
                        : RenderType.entityCutoutNoCull(IterClientRenderHelper.DWARVEN_HANDCANNON_TEX);
                effectiveBuffer = activeSource.getBuffer(weaponType);
            }
        }

        super.renderRecursively(
                stack,
                animatable,
                bone,
                type,
                buffer,
                effectiveBuffer,
                isReRender,
                partialTick,
                packedLightIn,
                packedOverlayIn,
                red,
                green,
                blue,
                alpha);
    }
}
