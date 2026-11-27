package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.MeleeCooldownProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复近战特效冷却 tick：仅服务端执行，条件改为严格大于 0.0 避免多减至 -1.0 与冗余同步。
 */
@Mixin(value = MeleeCooldownProcedure.class, remap = false)
public abstract class MeleeCooldownProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleMeleeCooldownTick(entity);
        ci.cancel();
    }
}
