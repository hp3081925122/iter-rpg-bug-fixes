package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 IterRpgModVariables 事件总线处理：reviveCaps() 替代 revive()，过滤假玩家并消除临时变量堆分配（MCR-04）。
 */
@Mixin(value = IterRpgModVariables.EventBusVariableHandlers.class, remap = false)
public abstract class IterRpgModVariablesEventBusMixin {
    @Inject(method = "onPlayerLoggedInSyncPlayerVariables", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeLoginSync(PlayerEvent.PlayerLoggedInEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.syncPlayerVarsSafe(event.getEntity());
        ci.cancel();
    }

    @Inject(method = "onPlayerRespawnedSyncPlayerVariables", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeRespawnSync(PlayerEvent.PlayerRespawnEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.syncPlayerVarsSafe(event.getEntity());
        ci.cancel();
    }

    @Inject(method = "onPlayerChangedDimensionSyncPlayerVariables", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeDimChangeSync(PlayerEvent.PlayerChangedDimensionEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.syncPlayerVarsSafe(event.getEntity());
        ci.cancel();
    }

    @Inject(method = "clonePlayer", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeClonePlayer(PlayerEvent.Clone event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.clonePlayerVariablesSafe(event);
        ci.cancel();
    }

    @Inject(method = "onPlayerLoggedIn", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeLoginSavedData(PlayerEvent.PlayerLoggedInEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.syncSavedDataOnLogin(event);
        ci.cancel();
    }

    @Inject(method = "onPlayerChangedDimension", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeDimChangeSavedData(PlayerEvent.PlayerChangedDimensionEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.syncSavedDataOnDimChange(event);
        ci.cancel();
    }
}
