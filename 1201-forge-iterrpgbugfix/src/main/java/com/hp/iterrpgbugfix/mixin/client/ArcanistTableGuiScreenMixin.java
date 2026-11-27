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
import net.thirdlife.iterrpg.client.gui.ArcanistTableGuiScreen;
import net.thirdlife.iterrpg.procedures.ArcanistTableButtonConditionProcedure;
import net.thirdlife.iterrpg.procedures.ArcanistTableButtonConditionReverseProcedure;
import net.thirdlife.iterrpg.procedures.Scroll1ConditionProcedure;
import net.thirdlife.iterrpg.procedures.SpellCopyConditionProcedure;
import net.thirdlife.iterrpg.procedures.SpellDiamondConditionProcedure;
import net.thirdlife.iterrpg.procedures.SpellEssenceConditionProcedure;
import net.thirdlife.iterrpg.procedures.SpellLapisConditionProcedure;
import net.thirdlife.iterrpg.procedures.SpellUpgradeConditionProcedure;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 GUI-05 & GUI-06：同步奥术台条件隐藏按钮的 visible/active 防止不可见仍可点击发声，并静态缓存全部背景与图标贴图。
 */
@Mixin(ArcanistTableGuiScreen.class)
public abstract class ArcanistTableGuiScreenMixin extends AbstractContainerScreen<ArcanistTableGuiMenu> {

    @Shadow(remap = false)
    @Final
    private Player entity;

    @Shadow(remap = false)
    ImageButton imagebutton_arcanist_table_button;

    protected ArcanistTableGuiScreenMixin(ArcanistTableGuiMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique
    private void iterBugFix$syncButtonState() {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled() || this.imagebutton_arcanist_table_button == null) {
            return;
        }
        boolean enabled = ArcanistTableButtonConditionProcedure.execute(this.entity);
        this.imagebutton_arcanist_table_button.visible = enabled;
        this.imagebutton_arcanist_table_button.active = enabled;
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
                IterClientRenderHelper.ARCANIST_TABLE_BG,
                this.leftPos,
                this.topPos,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);
        if (Scroll1ConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SCROLL_ICON_TEX, this.leftPos + 25, this.topPos + 35, 0.0F, 0.0F, 16, 16, 16, 16);
        }
        if (SpellCopyConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SPELL_COPY_NEW_TEX, this.leftPos + 60, this.topPos + 25, 0.0F, 0.0F, 54, 18, 54, 18);
        }
        if (ArcanistTableButtonConditionReverseProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.ARCANIST_BTN_DENY_TEX, this.leftPos + 77, this.topPos + 64, 0.0F, 0.0F, 20, 15, 20, 15);
        }
        if (SpellUpgradeConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SPELL_UPGRADE_BASE_TEX, this.leftPos + 60, this.topPos + 25, 0.0F, 0.0F, 54, 18, 54, 18);
        }
        if (SpellLapisConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SPELL_UPGRADE_LAPIS_TEX, this.leftPos + 60, this.topPos + 25, 0.0F, 0.0F, 54, 18, 54, 18);
        }
        if (SpellDiamondConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SPELL_UPGRADE_DIAMOND_TEX, this.leftPos + 60, this.topPos + 25, 0.0F, 0.0F, 54, 18, 54, 18);
        }
        if (SpellEssenceConditionProcedure.execute(this.entity)) {
            guiGraphics.blit(IterClientRenderHelper.SPELL_UPGRADE_ESSENCE_TEX, this.leftPos + 60, this.topPos + 25, 0.0F, 0.0F, 54, 18, 54, 18);
        }
        RenderSystem.disableBlend();
    }
}
