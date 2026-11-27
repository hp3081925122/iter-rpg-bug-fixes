package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.thirdlife.iterrpg.client.gui.GrimLockerGuiScreen;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 GUI-06 & GUI-07：静态缓存幽暗储物柜进度箭头贴图、消除每帧多次匿名查询，并修复 tears > 96.0 时箭头消失的边界缺陷。
 */
@Mixin(GrimLockerGuiScreen.class)
public abstract class GrimLockerGuiScreenMixin extends AbstractContainerScreen<GrimLockerGuiMenu> {

    @Shadow(remap = false)
    @Final
    private Level world;

    @Shadow(remap = false)
    @Final
    private int x;

    @Shadow(remap = false)
    @Final
    private int y;

    @Shadow(remap = false)
    @Final
    private int z;

    protected GrimLockerGuiScreenMixin(GrimLockerGuiMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
    private void iterBugFix$renderBgCachedAndClamped(GuiGraphics guiGraphics, float partialTicks, int gx, int gy, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        ci.cancel();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(
                IterClientRenderHelper.GRIM_LOCKER_BG,
                this.leftPos,
                this.topPos,
                0.0F,
                0.0F,
                this.imageWidth,
                this.imageHeight,
                this.imageWidth,
                this.imageHeight);

        double tears = -1.0;
        if (this.world != null) {
            BlockEntity blockEntity = this.world.getBlockEntity(new BlockPos(this.x, this.y, this.z));
            if (blockEntity != null) {
                tears = blockEntity.getPersistentData().getDouble("tears");
            }
        }

        ResourceLocation arrowTex;
        if (tears <= 0.0) {
            arrowTex = IterClientRenderHelper.GRIM_LOCKER_ARROW_0;
        } else if (tears <= 24.0) {
            arrowTex = IterClientRenderHelper.GRIM_LOCKER_ARROW_4;
        } else if (tears <= 48.0) {
            arrowTex = IterClientRenderHelper.GRIM_LOCKER_ARROW_3;
        } else if (tears <= 72.0) {
            arrowTex = IterClientRenderHelper.GRIM_LOCKER_ARROW_2;
        } else {
            arrowTex = IterClientRenderHelper.GRIM_LOCKER_ARROW_1;
        }
        guiGraphics.blit(arrowTex, this.leftPos + 101, this.topPos + 31, 0.0F, 0.0F, 7, 27, 7, 27);
        RenderSystem.disableBlend();
    }
}
