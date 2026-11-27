package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.thirdlife.iterrpg.client.screens.ManaOverlayOverlay;
import net.thirdlife.iterrpg.procedures.EtherbarProgressReturnProcedure;
import net.thirdlife.iterrpg.procedures.MageStatusReturnProcedure;
import net.thirdlife.iterrpg.procedures.ManaReturnProcedure;
import net.thirdlife.iterrpg.procedures.ReturnSpellNameProcedure;
import net.thirdlife.iterrpg.procedures.ReturnSpellNumberProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-39：将魔力条 GL 状态切换收敛进显示条件分支、移除无用对象分配、缓存纹理常量并钳制进度条 blit 宽度至 [0, 83]。
 */
@Mixin(value = ManaOverlayOverlay.class, remap = false)
public abstract class ManaOverlayOverlayMixin {

    @Inject(method = "eventHandler", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterBugFix$renderManaOverlaySafely(RenderGuiEvent.Pre event, CallbackInfo ci) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        ci.cancel();

        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        Player entity = mc.player;
        if (entity == null || !MageStatusReturnProcedure.execute(entity)) {
            return;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        try {
            int progress = Mth.clamp((int) EtherbarProgressReturnProcedure.execute(entity), 0, 83);
            int barWidth = Mth.clamp(83 - progress, 0, 83);
            event.getGuiGraphics().blit(IterClientRenderHelper.MANA_OVERLAY_TEX, 6, 5, 0.0F, 0.0F, 99, 50, 99, 50);
            event.getGuiGraphics().drawString(mc.font, ReturnSpellNumberProcedure.execute(entity), 11, 42, -16737844, false);
            event.getGuiGraphics().drawString(mc.font, ManaReturnProcedure.execute(entity), 11, 25, -16750900, false);
            event.getGuiGraphics().drawString(mc.font, ReturnSpellNameProcedure.execute(entity), 23, 42, -3381505, false);
            if (barWidth > 0) {
                event.getGuiGraphics().blit(IterClientRenderHelper.ETHERBAR_FULL_TEX, 9, 8, 0.0F, 0.0F, barWidth, 9, 83, 9);
            }
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
