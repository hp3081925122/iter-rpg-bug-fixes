package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.VoidMawFunctionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复虚空之口功能过程：移除客户端 Minecraft 裸引（MCR-03）、校验菜单与距离、改用标准整型 setRepairCost。
 */
@Mixin(value = VoidMawFunctionProcedure.class, remap = false)
public abstract class VoidMawFunctionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeVoidMawExecute(
            LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeVoidMaw(world, x, y, z, entity);
        ci.cancel();
    }
}
