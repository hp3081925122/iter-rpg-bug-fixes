package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.network.NetworkEvent;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

/**
 * 将 PlayerVariablesSyncMessage#handler 经由 DistExecutor 安全隔离至客户端并判空本地玩家（MCR-03 / MCR-04）。
 */
@Mixin(value = IterRpgModVariables.PlayerVariablesSyncMessage.class, remap = false)
public abstract class IterRpgModVariablesSyncMixin {
    @Shadow
    @Final
    private IterRpgModVariables.PlayerVariables data;

    @Inject(method = "handler", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeSyncHandler(
            IterRpgModVariables.PlayerVariablesSyncMessage message,
            Supplier<NetworkEvent.Context> contextSupplier,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        IterRpgModVariables.PlayerVariables payload = message != null
                ? ((IterRpgModVariablesSyncMixin) (Object) message).data
                : null;
        IterContainerHelper.handlePlayerVarsSyncMessage(payload, contextSupplier);
        ci.cancel();
    }
}
