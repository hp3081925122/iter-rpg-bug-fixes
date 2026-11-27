package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.StatCalculateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复四维属性重算：修正敏捷错乘 multiplier_str 为 multiplier_dex、基础值还原改比 getBaseValue、全部属性判空防 NPE。
 */
@Mixin(value = StatCalculateProcedure.class, remap = false)
public abstract class StatCalculateProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleStatCalculate(entity);
        ci.cancel();
    }
}
