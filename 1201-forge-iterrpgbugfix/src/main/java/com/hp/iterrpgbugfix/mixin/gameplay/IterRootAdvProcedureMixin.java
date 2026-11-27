package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.IterRootAdvProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复登录授予根进度（MCR-31）：补充进度对象判空，防止整合包裁剪进度导致进服空指针踢线。
 */
@Mixin(value = IterRootAdvProcedure.class, remap = false)
public abstract class IterRootAdvProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterBugFixHelper.safeGrantAdvancement(entity, "iter_rpg:iter_root");
        ci.cancel();
    }
}
