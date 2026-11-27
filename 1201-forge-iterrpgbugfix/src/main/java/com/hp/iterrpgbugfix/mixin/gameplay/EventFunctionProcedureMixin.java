package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraftforge.event.TickEvent;
import net.thirdlife.iterrpg.procedures.EventFunctionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 取消无实际逻辑的空转世界 tick 事件监听。
 */
@Mixin(value = EventFunctionProcedure.class, remap = false)
public abstract class EventFunctionProcedureMixin {

    @Inject(method = "onWorldTick", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onWorldTick(TickEvent.LevelTickEvent event, CallbackInfo ci) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            ci.cancel();
        }
    }
}
