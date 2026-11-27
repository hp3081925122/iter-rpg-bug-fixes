package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent;
import net.thirdlife.iterrpg.procedures.MageStatusReturnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MageStatusReturn 误挂 PlayerTickEvent 导致的每 tick 双端空转与堆分配。
 */
@Mixin(value = MageStatusReturnProcedure.class, remap = false)
public abstract class MageStatusReturnProcedureMixin {

    @Inject(method = "onPlayerTick", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$cancelEmptyTick(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "execute(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$fastExecute(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            cir.setReturnValue(IterBugFixHelper.getPlayerVarsOrDefault(entity).MageStatus);
        }
    }
}
