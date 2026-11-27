package com.hp.iterrpgbugfix.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * 客户端专属辅助方法，仅在 Dist.CLIENT 下由 DistExecutor 调用，确保物理专用服永不加载客户端类。
 */
public final class IterClientPacketHelper {
    private IterClientPacketHelper() {
    }

    public static void displayItemActivation(ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gameRenderer != null && stack != null && !stack.isEmpty()) {
            mc.gameRenderer.displayItemActivation(stack);
        }
    }
}
