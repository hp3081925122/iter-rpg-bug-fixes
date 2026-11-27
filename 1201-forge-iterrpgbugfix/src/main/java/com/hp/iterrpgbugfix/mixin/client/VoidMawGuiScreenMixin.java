package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.thirdlife.iterrpg.client.gui.VoidMawGuiScreen;
import net.thirdlife.iterrpg.procedures.VoidMawEnoughConditionProcedure;
import net.thirdlife.iterrpg.procedures.VoidMawNotEnoughProcedure;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 GUI-05 & GUI-06：同步虚空之口隐藏按钮的 visible/active 防止禁用态误点发声，并静态缓存背景与禁用贴图。
 */
@Mixin(VoidMawGuiScreen.class)
public abstract class VoidMawGuiScreenMixin extends AbstractContainerScreen<VoidMawGuiMenu> {

    @Shadow(remap = false)
    @Final
    private Player entity;

    @Shadow(remap = false)
    ImageButton imagebutton_void_maw_button;

    protected VoidMawGuiScreenMixin(VoidMawGuiMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique
    private void iterBugFix$syncButtonState() {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled() || this.imagebutton_void_maw_button == null) {
            return;
        }
        boolean enabled = VoidMawEnoughConditionProcedure.execute(this.entity);
        this.imagebutton_void_maw_button.visible = enabled;
        this.imagebutton_void_maw_button.active = enabled;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void iterBugFix$syncButtonOnInit(CallbackInfo ci) {
        this.iterBugFix$syncButtonState();
    }

    @Inject(method = "containerTick", at = @At("TAIL"))
    private void iterBugFix$syncButtonOnTick(CallbackInfo ci) {
        this.iterBugFix$syncButtonState();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void iterBugFix$syncButtonBeforeRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        this.iterBugFix$syncButtonState();
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void iterBugFix$renderBgCached(GuiGraphics guiGraphics, float partialTicks, int gx, int gy, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        ci.cancel();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(
                IterClientRenderHelper.VOID_MAW_BG,
                this.leftPos,
                this.topPos,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);
        if (VoidMawNotEnoughProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.VOID_MAW_BTN_DENY_TEX, this.leftPos + 73, this.topPos + 63, 0.0F, 0.0F, 29, 15, 29, 15);
        }
        RenderSystem.disableBlend();
    }
}
