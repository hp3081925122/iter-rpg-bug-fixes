package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.StatsExpLevelupProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复力量/敏捷/智慧升级：补齐 25 级上限校验、保留溢出经验、单次同步并使用可翻译 Component（MCR-43）。
 */
@Mixin(value = StatsExpLevelupProcedure.class, remap = false)
public abstract class StatsExpLevelupProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity sourceentity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleStatsExpLevelup(sourceentity);
        ci.cancel();
    }
}
