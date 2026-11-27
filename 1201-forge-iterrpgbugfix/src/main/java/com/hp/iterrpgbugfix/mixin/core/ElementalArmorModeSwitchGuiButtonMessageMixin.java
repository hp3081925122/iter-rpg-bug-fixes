package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.network.ElementalArmorModeSwitchGuiButtonMessage;
import net.thirdlife.iterrpg.world.inventory.ElementalArmorModeSwitchGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为元素护甲模式切换网络包增加服务端菜单、全套护甲与冷却校验，防止无限发包灌爆 workQueue（MCR-05）。
 */
@Mixin(value = ElementalArmorModeSwitchGuiButtonMessage.class, remap = false)
public abstract class ElementalArmorModeSwitchGuiButtonMessageMixin {
    @Inject(method = "handleButtonAction", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$guardArmorSwitchPacket(
            Player entity, int buttonID, int x, int y, int z, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (!(entity instanceof ServerPlayer sp)
                || !(sp.containerMenu instanceof ElementalArmorModeSwitchGuiMenu menu)
                || !menu.stillValid(sp)
                || buttonID < 0 || buttonID > 4
                || !IterContainerHelper.isWearingFullElementalArmor(sp)
                || IterBugFixHelper.getTagDouble(sp.getItemBySlot(EquipmentSlot.CHEST), "switchcooldown", 0.0) >= 1.0) {
            ci.cancel();
        }
    }
}
