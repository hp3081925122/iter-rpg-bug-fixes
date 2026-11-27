package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.TwiffleSpecializeProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 修复 MCR-08 与 MCR-03：支持 SHEARS_CARVE 与 forge:shears 标签（含副手）、仅服务端改方块、
 * 尊重事件取消、使用 hurtAndBreak 并消除专用服 checkGamemode 崩溃。
 */
@Mixin(value = TwiffleSpecializeProcedure.class, remap = false)
public abstract class TwiffleSpecializeProcedureMixin {

    @Inject(method = "onRightClickBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$onRightClickBlock(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleTwiffleSpecializeEvent(event);
    }

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void iterrpgbugfix$execute(
            @Nullable Event event,
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleTwiffleSpecializeDirect(event, world, x, y, z, entity);
    }
}
