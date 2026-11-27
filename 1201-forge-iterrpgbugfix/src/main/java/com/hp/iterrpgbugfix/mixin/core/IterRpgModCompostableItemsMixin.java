package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.thirdlife.iterrpg.init.IterRpgModCompostableItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复堆肥注册未包装进 enqueueWork 导致的并行启动竞态崩溃（MCR-02）。
 */
@Mixin(value = IterRpgModCompostableItems.class, remap = false)
public abstract class IterRpgModCompostableItemsMixin {
    @Inject(method = "addComposterItems", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$enqueueComposterItems(FMLCommonSetupEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.enqueueComposterRegistration(event);
        ci.cancel();
    }
}
