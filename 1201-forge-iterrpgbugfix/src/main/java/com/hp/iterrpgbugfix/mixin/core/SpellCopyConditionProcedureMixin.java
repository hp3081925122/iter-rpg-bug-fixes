package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.SpellCopyConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复奥术师台复制条件检查：校验容器类型、使用静态缓存标签并消除空槽 NPE。
 */
@Mixin(value = SpellCopyConditionProcedure.class, remap = false)
public abstract class SpellCopyConditionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeSpellCopyCondition(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.checkArcanistCondition(entity, 2));
    }
}
