package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.TradingScreenSlotMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 禁用客户端触发的矮人交易扣款数据包入口，交易事务已收归服务端容器原子执行，彻底根除 MCR-56 刷物与 MCR-05 越权发包。
 */
@Mixin(value = TradingScreenSlotMessage.class, remap = false)
public abstract class TradingScreenSlotMessageMixin {
    @Inject(method = "handleSlotAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$disableClientTradePacket(
            Player entity, int slot, int changeType, int meta, int x, int y, int z, CallbackInfo ci) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            ci.cancel();
        }
    }
}
