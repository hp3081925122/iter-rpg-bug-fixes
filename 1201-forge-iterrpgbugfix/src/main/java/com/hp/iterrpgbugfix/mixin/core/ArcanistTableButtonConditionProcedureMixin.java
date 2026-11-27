package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.ArcanistTableButtonConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复奥术师台按钮条件只读检查时反复 getOrCreateTag() 污染干净卷轴（MCR-22）及槽位空指针。
 */
@Mixin(value = ArcanistTableButtonConditionProcedure.class, remap = false)
public abstract class ArcanistTableButtonConditionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeArcanistButtonCondition(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.checkArcanistCondition(entity, 0));
    }
}
