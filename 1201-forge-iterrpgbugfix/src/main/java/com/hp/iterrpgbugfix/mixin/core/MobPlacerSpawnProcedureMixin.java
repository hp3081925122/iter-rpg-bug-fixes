package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.MobPlacerSpawnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MobPlacerSpawnProcedure 越权刷怪/刷地牢、16 处生成后判空外 NPE 与污染全局 ItemStack.EMPTY（MCR-05 / MCR-23）。
 */
@Mixin(value = MobPlacerSpawnProcedure.class, remap = false)
public abstract class MobPlacerSpawnProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeMobPlacerSpawn(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeMobPlacerSpawn(world, entity);
        ci.cancel();
    }
}
