package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.SkillIdolGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.SkillIdolGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为祭坛属性加点按钮网络包增加服务端容器类型与交互距离校验（MCR-05）。
 */
@Mixin(value = SkillIdolGuiButtonMessage.class, remap = false)
public abstract class SkillIdolGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardSkillIdolPacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof SkillIdolGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID < 0 || buttonID > 4) {
            ci.cancel();
        }
    }
}
