package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.ElementalArmorModeSwitchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SkillIdolGuiMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 统一加固其余 6 个方块/护甲容器菜单的 stillValid，根除 MCR-13 拆方块或远离后界面永不关闭问题。
 */
@Mixin({
        ArcanistTableGuiMenu.class,
        ElementalArmorModeSwitchGuiMenu.class,
        GnawerGuiMenu.class,
        GrimLockerGuiMenu.class,
        SkillIdolGuiMenu.class,
        VoidMawGuiMenu.class
})
public abstract class ContainerMenusHardeningMixin extends AbstractContainerMenu {
    protected ContainerMenusHardeningMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow(remap = false)
    private ContainerLevelAccess access;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validateContainerMenu(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        Object self = this;
        if (self instanceof ArcanistTableGuiMenu) {
            cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.ARCANIST_TABLE.get()));
        } else if (self instanceof GnawerGuiMenu) {
            cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.GNAWER.get()));
        } else if (self instanceof GrimLockerGuiMenu) {
            cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.GRIM_LOCKER.get()));
        } else if (self instanceof SkillIdolGuiMenu) {
            cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.OFFERING_ALTAR.get()));
        } else if (self instanceof VoidMawGuiMenu) {
            cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.VOID_MAW.get()));
        } else if (self instanceof ElementalArmorModeSwitchGuiMenu) {
            cir.setReturnValue(IterContainerHelper.isWearingFullElementalArmor(player));
        }
    }
}
