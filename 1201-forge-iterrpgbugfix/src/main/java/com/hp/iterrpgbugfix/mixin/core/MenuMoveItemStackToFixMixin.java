package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 MCR-61：Iter RPG 全部 9 个覆写 MCreator moveItemStackTo 模板的容器菜单在堆叠合并分支中，
 * 错误地将目标槽当前已有物品栈（空槽时为 ItemStack.EMPTY）传给 slot.mayPlace(itemstack)，而非待移入的源物品栈。
 * 本 Mixin 重定向该合并分支的第 0 处 Slot#mayPlace 调用，在容器与网络包修复开关启用时改为校验 incomingStack。
 */
@Mixin({
        ArcanistTableGuiMenu.class,
        CoinPouchGuiMenu.class,
        GnawerGuiMenu.class,
        GrimLockerGuiMenu.class,
        NetherBundleGuiMenu.class,
        NetherChestGuiMenu.class,
        SpellbookGuiMenu.class,
        TradingScreenMenu.class,
        VoidMawGuiMenu.class
})
public abstract class MenuMoveItemStackToFixMixin {

    @Redirect(
            method = "moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z",
                    ordinal = 0
            )
    )
    private boolean iterrpgbugfix$checkIncomingStackInMergeBranch(
            Slot slot,
            ItemStack existingStack,
            ItemStack incomingStack,
            int startIndex,
            int endIndex,
            boolean reverseDirection
    ) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return slot.mayPlace(incomingStack);
        }
        return slot.mayPlace(existingStack);
    }
}
