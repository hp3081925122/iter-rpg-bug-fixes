package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.ArmorCooldownProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复元素护甲冷却 tick：仅服务端执行并合并三项冷却为单次脏检查同步，消除 60 包/秒同步风暴。
 */
@Mixin(value = ArmorCooldownProcedure.class, remap = false)
public abstract class ArmorCooldownProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleArmorCooldownTick(entity);
        ci.cancel();
    }
}
