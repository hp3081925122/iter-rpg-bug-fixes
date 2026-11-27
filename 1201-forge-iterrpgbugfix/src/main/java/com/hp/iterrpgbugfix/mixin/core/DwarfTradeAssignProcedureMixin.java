package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterTradeHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.DwarfTradeAssignProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将矮人交易分配改为内存缓存、修正权重抽取 Off-By-One、防止空池崩服与空气商品、跳过矮人战士。
 */
@Mixin(value = DwarfTradeAssignProcedure.class, remap = false)
public abstract class DwarfTradeAssignProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$cachedAssignTrades(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterTradeHelper.assignDwarfTrades(entity);
        ci.cancel();
    }
}
