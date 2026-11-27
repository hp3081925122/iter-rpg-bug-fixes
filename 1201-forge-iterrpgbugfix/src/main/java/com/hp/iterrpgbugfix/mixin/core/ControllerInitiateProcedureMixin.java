package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ControllerInitiateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;

/**
 * 拦截含客户端 Checkbox 强引用的 ControllerInitiateProcedure，防止任何误调用导致物理专用服崩溃（MCR-03）。
 */
@Mixin(value = ControllerInitiateProcedure.class, remap = false)
public abstract class ControllerInitiateProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$blockUnsafeExecute(LevelAccessor world, HashMap<?, ?> guistate, CallbackInfo ci) {
        if (IterBugFixConfig.isDedicatedServerFixesEnabled() || IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            ci.cancel();
        }
    }
}
