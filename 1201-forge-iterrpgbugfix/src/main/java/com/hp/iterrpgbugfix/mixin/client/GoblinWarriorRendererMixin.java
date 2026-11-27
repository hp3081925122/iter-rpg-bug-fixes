package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.thirdlife.iterrpg.client.model.Modeltech_goblin_warrior;
import net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer;
import net.thirdlife.iterrpg.entity.GoblinWarriorEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-37：将 GoblinWarriorRenderer 中 5 个武器渲染层的每帧 bakeLayer 替换为共享预烘焙缓存模型。
 */
@Mixin(GoblinWarriorRenderer.class)
public abstract class GoblinWarriorRendererMixin
        extends MobRenderer<GoblinWarriorEntity, Modeltech_goblin_warrior<GoblinWarriorEntity>> {

    protected GoblinWarriorRendererMixin(
            EntityRendererProvider.Context context,
            Modeltech_goblin_warrior<GoblinWarriorEntity> model,
            float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void iterBugFix$cacheGoblinWeaponLayers(EntityRendererProvider.Context context, CallbackInfo ci) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            IterClientRenderHelper.replaceGoblinWarriorBakeLayers(this, context, this.layers);
        }
    }
}
