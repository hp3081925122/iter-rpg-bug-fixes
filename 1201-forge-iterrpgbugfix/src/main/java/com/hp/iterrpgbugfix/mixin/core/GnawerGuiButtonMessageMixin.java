package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.GnawerGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为噬魔台按钮网络包增加服务端容器类型与交互距离校验，封堵跨容器改槽（MCR-05）。
 */
@Mixin(value = GnawerGuiButtonMessage.class, remap = false)
public abstract class GnawerGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardGnawerPacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof GnawerGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID != 0) {
            ci.cancel();
            return;
        }
        IterContainerHelper.executeGnawer(sp);
        ci.cancel();
    }
}
