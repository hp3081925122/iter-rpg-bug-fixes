package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.thirdlife.iterrpg.client.model.Modelunbound_soul;
import net.thirdlife.iterrpg.client.renderer.UnboundSoulRenderer;
import net.thirdlife.iterrpg.entity.UnboundSoulEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-37：将 UnboundSoulRenderer 发光层的每帧 bakeLayer + new Modelunbound_soul 替换为直接复用父模型。
 */
@Mixin(UnboundSoulRenderer.class)
public abstract class UnboundSoulRendererMixin
        extends MobRenderer<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>> {

    protected UnboundSoulRendererMixin(
            EntityRendererProvider.Context context,
            Modelunbound_soul<UnboundSoulEntity> model,
            float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void iterBugFix$replaceGlowLayer(EntityRendererProvider.Context context, CallbackInfo ci) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            IterClientRenderHelper.replaceUnboundSoulGlowLayer(this, this.layers);
        }
    }
}
