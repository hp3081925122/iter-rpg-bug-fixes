package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.thirdlife.iterrpg.init.IterRpgModCuriosRenderers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 Curios 渲染器注册补充 Dist.CLIENT 守卫并将客户端注册安全移入 enqueueWork（MCR-02 / MCR-03）。
 */
@Mixin(value = IterRpgModCuriosRenderers.class, remap = false)
public abstract class IterRpgModCuriosRenderersMixin {
    @Inject(method = "registerLayers", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardRegisterLayers(CallbackInfo ci) {
        if (IterBugFixConfig.isDedicatedServerFixesEnabled() && FMLEnvironment.dist != Dist.CLIENT) {
            ci.cancel();
        }
    }

    @Inject(method = "clientSetup", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardClientSetup(FMLClientSetupEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        if (FMLEnvironment.dist != Dist.CLIENT) {
            ci.cancel();
            return;
        }
        IterContainerHelper.enqueueClientCuriosSetup(event);
        ci.cancel();
    }
}
