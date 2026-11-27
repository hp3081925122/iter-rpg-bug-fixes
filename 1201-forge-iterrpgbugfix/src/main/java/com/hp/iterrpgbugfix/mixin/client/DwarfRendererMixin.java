package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.thirdlife.iterrpg.client.model.Modeldwarf;
import net.thirdlife.iterrpg.client.renderer.DwarfRenderer;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-37：将 DwarfRenderer 中 8 个职业与武器渲染层的每帧 bakeLayer + new Model 替换为构造期预烘焙缓存。
 */
@Mixin(DwarfRenderer.class)
public abstract class DwarfRendererMixin extends MobRenderer<DwarfEntity, Modeldwarf<DwarfEntity>> {

    protected DwarfRendererMixin(EntityRendererProvider.Context context, Modeldwarf<DwarfEntity> model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void iterBugFix$cacheDwarfBakeLayers(EntityRendererProvider.Context context, CallbackInfo ci) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            IterClientRenderHelper.replaceDwarfBakeLayers(this, context, this.layers);
        }
    }
}
