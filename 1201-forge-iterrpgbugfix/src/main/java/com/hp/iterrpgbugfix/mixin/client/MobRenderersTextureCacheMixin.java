package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 统一在 LivingEntityRenderer#getRenderType 热路径拦截 44 个 Iter RPG 实体渲染器的纹理查询，
 * 直接返回静态缓存 ResourceLocation，消除每渲染帧重复分配对象并避免合成桥接方法警告。
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MobRenderersTextureCacheMixin {

    @Redirect(
            method = "getRenderType",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"
            )
    )
    private ResourceLocation iterBugFix$returnCachedMobTexture(LivingEntityRenderer<?, ?> instance, Entity entity) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            ResourceLocation cached = IterClientRenderHelper.getCachedMobRendererTexture(instance.getClass());
            if (cached != null) {
                return cached;
            }
        }
        return invokeOriginal(instance, entity);
    }

    @SuppressWarnings("unchecked")
    private static <E extends Entity> ResourceLocation invokeOriginal(LivingEntityRenderer<?, ?> renderer, E entity) {
        return ((LivingEntityRenderer<net.minecraft.world.entity.LivingEntity, ?>) renderer)
                .getTextureLocation((net.minecraft.world.entity.LivingEntity) entity);
    }
}
