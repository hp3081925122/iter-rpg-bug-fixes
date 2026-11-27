package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.client.gui.MobPlacerGUIScreen;
import net.thirdlife.iterrpg.world.inventory.MobPlacerGUIMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-22 & GUI-07：MobPlacer 界面只读渲染坐标文本（永不污染 ItemStack.EMPTY）并补齐坐标间空格。
 */
@Mixin(MobPlacerGUIScreen.class)
public abstract class MobPlacerGUIScreenMixin extends AbstractContainerScreen<MobPlacerGUIMenu> {

    @Shadow(remap = false)
    @Final
    private Player entity;

    protected MobPlacerGUIScreenMixin(MobPlacerGUIMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
    private void iterBugFix$renderSafeCoordinates(GuiGraphics guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        ci.cancel();
        guiGraphics.drawString(this.font, IterClientRenderHelper.formatMobPlacerCoordinates(this.entity), 16, 10, -12829636, false);
    }
}
