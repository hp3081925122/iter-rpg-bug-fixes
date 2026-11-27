package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ArcanistTableFunctionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复奥术师台核心过程：校验菜单、先抽战利品再扣费、安全授予进度（MCR-31）与杜绝污染 ItemStack.EMPTY。
 */
@Mixin(value = ArcanistTableFunctionProcedure.class, remap = false)
public abstract class ArcanistTableFunctionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeArcanistTableExecute(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeArcanistTable(world, entity);
        ci.cancel();
    }
}
