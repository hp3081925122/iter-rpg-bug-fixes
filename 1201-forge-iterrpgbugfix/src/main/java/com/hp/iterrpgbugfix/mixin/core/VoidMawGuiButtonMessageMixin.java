package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.VoidMawGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为虚空之口按钮网络包增加服务端容器类型与交互距离校验，封堵随身跨容器白嫖（MCR-05）。
 */
@Mixin(value = VoidMawGuiButtonMessage.class, remap = false)
public abstract class VoidMawGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardVoidMawPacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof VoidMawGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID != 0) {
            ci.cancel();
            return;
        }
        IterContainerHelper.executeVoidMaw(sp.level(), menu.x, menu.y, menu.z, sp);
        ci.cancel();
    }
}
