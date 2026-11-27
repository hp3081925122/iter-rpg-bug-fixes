package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.ChainedMobTickProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复被锁链束缚生物每刻逻辑：仅服务端传送并避免跨维度拉扯。
 */
@Mixin(value = ChainedMobTickProcedure.class, remap = false)
public abstract class ChainedMobTickProcedureMixin {

    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(Event event, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runChainedMobTick(entity);
        ci.cancel();
    }
}