package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.world.inventory.MobPlacerGUIMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * 为下界包裹、法术书与生物放置器便携菜单锁定当前打开的手持槽位并加固 stillValid（MCR-06 / MCR-13）。
 */
@Mixin({NetherBundleGuiMenu.class, SpellbookGuiMenu.class, MobPlacerGUIMenu.class})
public abstract class PortableMenusLockMixin extends AbstractContainerMenu {
    @Shadow(remap = false)
    private Supplier<Boolean> boundItemMatcher;

    protected PortableMenusLockMixin(@Nullable MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Unique
    private Item iterrpgbugfix$expectedPortableItem() {
        Object self = this;
        if (self instanceof NetherBundleGuiMenu) {
            return IterRpgModItems.NETHER_BUNDLE.get();
        }
        if (self instanceof SpellbookGuiMenu) {
            return IterRpgModItems.SPELL_BOOK.get();
        }
        return IterRpgModItems.MOB_PLACER.get();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()
                && IterContainerHelper.isLockedPortableSlotClick(this, slotId, button, clickType, player, this.iterrpgbugfix$expectedPortableItem())) {
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validatePortableMenu(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        Object self = this;
        if (self instanceof MobPlacerGUIMenu) {
            boolean valid = player != null
                    && player.isAlive()
                    && player.hasPermissions(2)
                    && player.isCreative()
                    && player.getMainHandItem().is(IterRpgModItems.MOB_PLACER.get());
            cir.setReturnValue(valid);
            return;
        }
        boolean holding = IterContainerHelper.isHoldingPortableItem(player, this.iterrpgbugfix$expectedPortableItem());
        if (holding && this.boundItemMatcher != null) {
            holding = Boolean.TRUE.equals(this.boundItemMatcher.get());
        }
        cir.setReturnValue(holding);
    }
}
