package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterTradeHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.TradePrice3ConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复矮人交易槽 3 价格边界比较（> 改为 >=）并校验限购库存。
 */
@Mixin(value = TradePrice3ConditionProcedure.class, remap = false)
public abstract class TradePrice3ConditionProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$checkPrice3(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterTradeHelper.cannotBuyTradeSlot(entity, 3));
    }
}
