package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.resources.ResourceLocation;
import net.thirdlife.iterrpg.item.DwarvenHandcannonItem;
import net.thirdlife.iterrpg.item.model.DwarvenHandcannonItemModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-38：缓存矮人手炮 GeckoLib 模型的 3 个 ResourceLocation，消除每帧重复分配。
 */
@Mixin(value = DwarvenHandcannonItemModel.class, remap = false)
public abstract class DwarvenHandcannonItemModelMixin {

    @Inject(
            method = "getAnimationResource(Lnet/thirdlife/iterrpg/item/DwarvenHandcannonItem;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheAnimationResource(DwarvenHandcannonItem animatable, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.DWARVEN_HANDCANNON_ANIM);
        }
    }

    @Inject(
            method = "getModelResource(Lnet/thirdlife/iterrpg/item/DwarvenHandcannonItem;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheModelResource(DwarvenHandcannonItem animatable, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.DWARVEN_HANDCANNON_MODEL);
        }
    }

    @Inject(
            method = "getTextureResource(Lnet/thirdlife/iterrpg/item/DwarvenHandcannonItem;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void iterBugFix$cacheTextureResource(DwarvenHandcannonItem animatable, CallbackInfoReturnable<ResourceLocation> cir) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()) {
            cir.setReturnValue(IterClientRenderHelper.DWARVEN_HANDCANNON_TEX);
        }
    }
}
