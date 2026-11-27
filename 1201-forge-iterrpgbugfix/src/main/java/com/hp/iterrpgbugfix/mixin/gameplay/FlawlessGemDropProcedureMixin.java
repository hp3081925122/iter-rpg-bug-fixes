package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.level.BlockEvent;
import net.thirdlife.iterrpg.procedures.FlawlessGemDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复无瑕宝石矿石掉落：不再要求必须有时运附魔、遵循精准采集与方块掉落规则、过滤非矿石方块。
 */
@Mixin(value = FlawlessGemDropProcedure.class, remap = false)
public abstract class FlawlessGemDropProcedureMixin {

    @Inject(method = "onBlockBreak", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onBlockBreak(BlockEvent.BreakEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleFlawlessGemDrop(event);
        ci.cancel();
    }
}
