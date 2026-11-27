package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SacredSaplingGrowProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复神圣树苗生长过程，改用原生 ConfiguredFeature 放置替代命令执行。
 */
@Mixin(value = SacredSaplingGrowProcedure.class, remap = false)
public abstract class SacredSaplingGrowProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(
        LevelAccessor world,
        double x,
        double y,
        double z,
        CallbackInfo ci
    ) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleSacredSaplingGrow(world, x, y, z);
        ci.cancel();
    }
}
