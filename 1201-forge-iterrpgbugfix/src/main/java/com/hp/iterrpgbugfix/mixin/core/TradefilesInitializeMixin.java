package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterTradeHelper;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.thirdlife.iterrpg.TradefilesInitialize;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 TradefilesInitialize 重复条目、流资源泄漏、日志格式及厨师交易池错名。
 */
@Mixin(value = TradefilesInitialize.class, remap = false)
public abstract class TradefilesInitializeMixin {
    @Inject(method = "onCommonSetup", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeInitTradeFiles(FMLCommonSetupEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterTradeHelper.initializeTradeFiles();
        ci.cancel();
    }
}
