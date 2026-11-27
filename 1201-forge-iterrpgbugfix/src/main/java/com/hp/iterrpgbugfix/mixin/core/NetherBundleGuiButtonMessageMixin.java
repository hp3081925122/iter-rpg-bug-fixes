package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.NetherBundleGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 校验下界包裹按钮包必须由打开了 NetherBundleGuiMenu 的服务端玩家发起（MCR-05）。
 */
@Mixin(value = NetherBundleGuiButtonMessage.class, remap = false)
public abstract class NetherBundleGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardNetherBundlePacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof NetherBundleGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID != 0) {
            ci.cancel();
            return;
        }
        IterContainerHelper.executeNetherBundleTransfer(sp.level(), sp);
        ci.cancel();
    }
}
