package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.WitchmudConvertProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 修复 MCR-03 与 MCR-22：巫泥转化使用只读 NBT 访问消除 getOrCreateTag 污染、
 * 尊重事件取消、仅服务端改方块并消除专用服 checkGamemode 崩溃。
 */
@Mixin(value = WitchmudConvertProcedure.class, remap = false)
public abstract class WitchmudConvertProcedureMixin {

    @Inject(method = "onRightClickBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$onRightClickBlock(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleWitchmudConvertEvent(event);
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
        IterBlockHelper.handleWitchmudConvertDirect(event, world, x, y, z, entity);
    }
}
