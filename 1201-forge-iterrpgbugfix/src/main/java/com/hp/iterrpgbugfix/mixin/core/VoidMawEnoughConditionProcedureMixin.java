package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.VoidMawEnoughConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复虚空之口按钮显示条件：移除客户端 Minecraft 裸引（MCR-03）并只读 hasTag() 消除每帧空 NBT 污染（MCR-22）。
 */
@Mixin(value = VoidMawEnoughConditionProcedure.class, remap = false)
public abstract class VoidMawEnoughConditionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeVoidMawCondition(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.checkVoidMawCondition(entity));
    }
}
