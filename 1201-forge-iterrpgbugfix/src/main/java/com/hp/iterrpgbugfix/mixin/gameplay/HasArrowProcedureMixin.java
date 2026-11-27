package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.HasArrowProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复箭矢存在检测过程，支持全部原版箭矢标签、副手槽位与创造模式安全判定。
 */
@Mixin(value = HasArrowProcedure.class, remap = false)
public abstract class HasArrowProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterGameplayHelper.handleHasArrow(entity));
    }
}
