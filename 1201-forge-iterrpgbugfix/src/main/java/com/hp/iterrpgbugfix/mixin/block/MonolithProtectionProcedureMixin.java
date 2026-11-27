package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.MonolithProtectionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 修复 MCR-03、MCR-23 与 MCR-43：独石碑保护区补齐 Level.OVERWORLD 维度限制、
 * 消除专用服 checkGamemode 崩溃、空手不再对 Items.AIR 施加冷却，并直接发送可翻译组件。
 */
@Mixin(value = MonolithProtectionProcedure.class, remap = false)
public abstract class MonolithProtectionProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void iterrpgbugfix$execute(
            @Nullable Event event,
            LevelAccessor world,
            BlockState blockstate,
            Entity entity,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleMonolithProtection(event, world, blockstate, entity);
    }
}
