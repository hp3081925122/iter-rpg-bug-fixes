package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.thirdlife.iterrpg.block.listener.ClientListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为缺乏 Dist.CLIENT 类注解的 ClientListener 补充运行端守卫，并使用 require = 0 兼容物理专用服 @OnlyIn 剥离（MCR-03）。
 */
@Mixin(value = ClientListener.class, remap = false)
public abstract class ClientListenerMixin {
    @Inject(method = "registerRenderers", at = @At("HEAD"), cancellable = true, require = 0)
    private static void iterrpgbugfix$guardRegisterRenderers(CallbackInfo ci) {
        if (IterBugFixConfig.isDedicatedServerFixesEnabled() && FMLEnvironment.dist != Dist.CLIENT) {
            ci.cancel();
        }
    }
}
