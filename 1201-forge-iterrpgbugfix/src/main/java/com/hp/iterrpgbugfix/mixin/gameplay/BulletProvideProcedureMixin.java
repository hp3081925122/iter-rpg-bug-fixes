package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.BulletProvideProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复矮人手炮供弹过程，支持完整 36 格背包与副手检索并仅在服务端安全消耗弹药。
 */
@Mixin(value = BulletProvideProcedure.class, remap = false)
public abstract class BulletProvideProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(Entity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterGameplayHelper.handleBulletProvide(entity));
    }
}
