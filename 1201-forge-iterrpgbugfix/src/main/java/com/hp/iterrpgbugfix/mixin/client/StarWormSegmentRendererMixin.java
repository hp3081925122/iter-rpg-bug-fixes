package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.thirdlife.iterrpg.client.model.Modelstar_worm_head;
import net.thirdlife.iterrpg.client.renderer.StarWormSegmentRenderer;
import net.thirdlife.iterrpg.entity.StarWormSegmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-37：将 StarWormSegmentRenderer 中体节与尾节 2 处每帧 bakeLayer 替换为构造期预烘焙缓存。
 */
@Mixin(StarWormSegmentRenderer.class)
public abstract class StarWormSegmentRendererMixin
        extends MobRenderer<StarWormSegmentEntity, Modelstar_worm_head<StarWormSegmentEntity>> {

    protected StarWormSegmentRendererMixin(
            EntityRendererProvider.Context context,
            Modelstar_worm_head<StarWormSegmentEntity> model,
            float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void iterBugFix$cacheStarWormSegmentLayers(EntityRendererProvider.Context context, CallbackInfo ci) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            IterClientRenderHelper.replaceStarWormSegmentBakeLayers(this, context, this.layers);
        }
    }
}
