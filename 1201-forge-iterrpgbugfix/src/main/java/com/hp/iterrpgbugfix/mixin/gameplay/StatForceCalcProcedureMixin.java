package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.StatCalculateProcedure;
import net.thirdlife.iterrpg.procedures.StatForceCalcProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复四维强制重算：限定仅服务端执行，消除客户端每 tick 读写 PersistentData。
 */
@Mixin(value = StatForceCalcProcedure.class, remap = false)
public abstract class StatForceCalcProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        if (entity != null && !entity.level().isClientSide() && entity.getPersistentData().getBoolean("iterstatcalc")) {
            entity.getPersistentData().putBoolean("iterstatcalc", false);
            StatCalculateProcedure.execute(entity);
        }
        ci.cancel();
    }
}
