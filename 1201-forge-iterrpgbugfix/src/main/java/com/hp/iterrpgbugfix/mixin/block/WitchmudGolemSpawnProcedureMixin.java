package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.WitchmudGolemSpawnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * 修复巫泥召唤泥偶时在 y=-69 虚空刷香蒲掉落物的漏洞，并补齐服务端与事件取消守卫。
 */
@Mixin(value = WitchmudGolemSpawnProcedure.class, remap = false)
public abstract class WitchmudGolemSpawnProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V",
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
            BlockState blockstate,
            Entity entity,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleWitchmudGolemSpawn(event, world, x, y, z, blockstate, entity);
    }
}
