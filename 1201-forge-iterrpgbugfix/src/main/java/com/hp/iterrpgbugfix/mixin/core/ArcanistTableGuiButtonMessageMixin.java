package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.ArcanistTableGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为奥术师台按钮网络包增加服务端容器类型与交互距离校验，封堵跨容器远程越权（MCR-05）。
 */
@Mixin(value = ArcanistTableGuiButtonMessage.class, remap = false)
public abstract class ArcanistTableGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardArcanistTablePacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof ArcanistTableGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID != 0) {
            ci.cancel();
            return;
        }
        IterContainerHelper.executeArcanistTable(sp.level(), sp);
        ci.cancel();
    }
}
