package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.VasesConfigConditionProcedure;
import net.thirdlife.iterrpg.world.features.TwiffleFeatureFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 Twiffle 植物生成特征错误绑定古花瓶配置开关的问题。
 */
@Mixin(TwiffleFeatureFeature.class)
public abstract class TwiffleFeatureFeatureMixin {

    @Redirect(
            method = "place",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/VasesConfigConditionProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;)Z",
                    remap = false
            )
    )
    private boolean iterrpgbugfix$bypassVaseConfigCheck(LevelAccessor world) {
        if (IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return true;
        }
        return VasesConfigConditionProcedure.execute(world);
    }
}
