package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为 MapVariables#get 补充服务器与主世界判空保护，避免生命周期竞态 NPE（MCR-04）。
 */
@Mixin(value = IterRpgModVariables.MapVariables.class, remap = false)
public abstract class IterRpgModVariablesMapMixin {
    @Shadow
    private static IterRpgModVariables.MapVariables clientSide;

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeMapVariablesGet(
            LevelAccessor world,
            CallbackInfoReturnable<IterRpgModVariables.MapVariables> cir) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.getMapVariablesSafe(world, clientSide));
    }
}
