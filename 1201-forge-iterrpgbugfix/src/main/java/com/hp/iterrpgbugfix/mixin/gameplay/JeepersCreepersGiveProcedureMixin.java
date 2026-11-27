package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.entity.GiantSpiderEntity;
import net.thirdlife.iterrpg.procedures.JeepersCreepersGiveProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复巨型蜘蛛战斗进度（MCR-31）：补充进度对象判空防止 NPE 崩服。
 */
@Mixin(value = JeepersCreepersGiveProcedure.class, remap = false)
public abstract class JeepersCreepersGiveProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, Entity sourceentity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        if (entity != null && sourceentity != null) {
            if (sourceentity instanceof Player && entity instanceof GiantSpiderEntity) {
                IterBugFixHelper.safeGrantAdvancement(sourceentity, "iter_rpg:jeepers_creepers");
            } else if (entity instanceof Player && sourceentity instanceof GiantSpiderEntity) {
                IterBugFixHelper.safeGrantAdvancement(entity, "iter_rpg:jeepers_creepers");
            }
        }
        ci.cancel();
    }
}
