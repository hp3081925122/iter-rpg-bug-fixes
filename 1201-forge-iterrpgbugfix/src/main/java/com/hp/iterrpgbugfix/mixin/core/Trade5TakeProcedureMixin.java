package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterTradeHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.Trade5TakeProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为矮人交易槽 5 扣款过程补充服务端、容器、余额与限购校验，防止金币与库存扣成负数。
 */
@Mixin(value = Trade5TakeProcedure.class, remap = false)
public abstract class Trade5TakeProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeTrade5Take(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterTradeHelper.executeServerTradeTake(world, entity, 5);
        ci.cancel();
    }
}
