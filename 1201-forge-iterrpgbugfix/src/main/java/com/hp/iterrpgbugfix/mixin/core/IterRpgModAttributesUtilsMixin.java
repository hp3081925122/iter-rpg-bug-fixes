package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 补齐玩家克隆时遗漏的 3 个远程属性并全部判空防止 NPE（MCR-26）。
 */
@Mixin(targets = "net.thirdlife.iterrpg.init.IterRpgModAttributes$Utils", remap = false)
public abstract class IterRpgModAttributesUtilsMixin {
    @Inject(method = "persistAttributes", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$persistAllAttributes(PlayerEvent.Clone event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterContainerHelper.persistAllPlayerAttributes(event);
        ci.cancel();
    }
}
