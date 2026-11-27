package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.CoinPouchGuiSlotMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 禁用客户端触发的钱币袋扣款数据包入口，根除 MCR-56 屏蔽发包刷金币块与 MCR-05 远程越权提取。
 */
@Mixin(value = CoinPouchGuiSlotMessage.class, remap = false)
public abstract class CoinPouchGuiSlotMessageMixin {
    @Inject(method = "handleSlotAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$disableClientCoinPacket(
            Player entity, int slot, int changeType, int meta, int x, int y, int z, CallbackInfo ci) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            ci.cancel();
        }
    }
}
