package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.PlayerItemRegenProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复玩家装备再生 tick：仅服务端执行、消除满血每 tick 同步风暴、保护饱和度非负、缓存回血次数并改用 heal(1.0F)。
 */
@Mixin(value = PlayerItemRegenProcedure.class, remap = false)
public abstract class PlayerItemRegenProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handlePlayerItemRegenTick(entity);
        ci.cancel();
    }
}
