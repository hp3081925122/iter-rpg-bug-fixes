package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.network.IterBugFixNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.thirdlife.iterrpg.client.gui.ElementalControllerGuiScreen;
import net.thirdlife.iterrpg.world.inventory.ElementalControllerGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-03 & GUI-01：关闭元素控制器界面时将 5 个复选框状态经 C2S 包发往服务端同步、缓存背景贴图并清理静态 guistate。
 */
@Mixin(ElementalControllerGuiScreen.class)
public abstract class ElementalControllerGuiScreenMixin extends AbstractContainerScreen<ElementalControllerGuiMenu> {

    @Shadow(remap = false)
    Checkbox earthcheck;

    @Shadow(remap = false)
    Checkbox watercheck;

    @Shadow(remap = false)
    Checkbox aircheck;

    @Shadow(remap = false)
    Checkbox firecheck;

    @Shadow(remap = false)
    Checkbox voidcheck;

    @Unique
    private boolean iterBugFix$synced = false;

    protected ElementalControllerGuiScreenMixin(ElementalControllerGuiMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique
    private void iterBugFix$syncToServerIfNeeded() {
        if (this.iterBugFix$synced) {
            return;
        }
        if (!IterBugFixConfig.isDedicatedServerFixesEnabled() && !IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        this.iterBugFix$synced = true;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getConnection() == null) {
            return;
        }
        boolean earth = this.earthcheck != null && this.earthcheck.selected();
        boolean water = this.watercheck != null && this.watercheck.selected();
        boolean air = this.aircheck != null && this.aircheck.selected();
        boolean fire = this.firecheck != null && this.firecheck.selected();
        boolean voidEl = this.voidcheck != null && this.voidcheck.selected();
        IterBugFixNetwork.sendElementalControllerSync(earth, water, air, fire, voidEl);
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
                IterClientRenderHelper.ELEMENTAL_CONTROLLER_BG,
                this.leftPos,
                this.topPos,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);
        guiGraphics.blit(IterClientRenderHelper.ELEMENTAL_EARTH_ACTIVE, this.leftPos + 9, this.topPos + 47, 0.0F, 0.0F, 16, 16, 16, 16);
        guiGraphics.blit(IterClientRenderHelper.ELEMENTAL_WATER_ACTIVE, this.leftPos + 33, this.topPos + 47, 0.0F, 0.0F, 16, 16, 16, 16);
        guiGraphics.blit(IterClientRenderHelper.ELEMENTAL_AIR_ACTIVE, this.leftPos + 57, this.topPos + 47, 0.0F, 0.0F, 16, 16, 16, 16);
        guiGraphics.blit(IterClientRenderHelper.ELEMENTAL_FIRE_ACTIVE, this.leftPos + 81, this.topPos + 47, 0.0F, 0.0F, 16, 16, 16, 16);
        guiGraphics.blit(IterClientRenderHelper.ELEMENTAL_VOID_ACTIVE, this.leftPos + 105, this.topPos + 47, 0.0F, 0.0F, 16, 16, 16, 16);
        RenderSystem.disableBlend();
    }

    @Inject(method = "keyPressed", at = @At("HEAD"))
    private void iterBugFix$syncBeforeEscClose(int key, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (key == 256) {
            this.iterBugFix$syncToServerIfNeeded();
        }
    }

    @Override
    public void onClose() {
        this.iterBugFix$syncToServerIfNeeded();
        super.onClose();
    }

    @Override
    public void removed() {
        this.iterBugFix$syncToServerIfNeeded();
        super.removed();
        if (IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            ElementalControllerGuiMenu.guistate.clear();
        }
    }
}
