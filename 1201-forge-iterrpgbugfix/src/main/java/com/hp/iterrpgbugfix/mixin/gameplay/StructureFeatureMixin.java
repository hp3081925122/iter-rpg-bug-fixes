package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.thirdlife.iterrpg.world.features.StructureFeature;
import net.thirdlife.iterrpg.world.features.configurations.StructureFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 StructureFeature（MCR-52）：补充 WorldGenRegion 3×3 区块边界裁剪、全 3 种镜像、服务端判空与 Optional get 加载。
 */
@Mixin(StructureFeature.class)
public abstract class StructureFeatureMixin {

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$place(FeaturePlaceContext<StructureFeatureConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterGameplayHelper.handleStructureFeaturePlace(context));
    }
}
