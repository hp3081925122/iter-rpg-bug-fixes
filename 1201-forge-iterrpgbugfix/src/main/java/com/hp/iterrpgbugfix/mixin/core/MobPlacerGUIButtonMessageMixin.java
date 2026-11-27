package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.MobPlacerGUIButtonMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为 MobPlacer 按钮网络包强制增加 OP 权限、创造模式、打开菜单与主手物品校验，封堵远程炸服漏洞（MCR-05）。
 */
@Mixin(value = MobPlacerGUIButtonMessage.class, remap = false)
public abstract class MobPlacerGUIButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardMobPlacerPacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!IterContainerHelper.isValidMobPlacerOperator(entity)) {
            ci.cancel();
        }
    }
}
