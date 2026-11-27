package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.StatsExpLevelUpVitProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复体质升级：属性判空防 NPE、保留溢出经验、单次同步并使用可翻译 Component（MCR-43）。
 */
@Mixin(value = StatsExpLevelUpVitProcedure.class, remap = false)
public abstract class StatsExpLevelUpVitProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleStatsExpLevelupVit(entity);
        ci.cancel();
    }
}
