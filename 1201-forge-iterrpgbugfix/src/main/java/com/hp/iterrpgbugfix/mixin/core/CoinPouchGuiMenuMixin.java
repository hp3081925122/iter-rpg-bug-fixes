package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * 彻底修复钱币袋容器菜单（MCR-56 / MCR-06 / MCR-04）：
 * 1. 锁定当前打开的手持钱袋槽位；
 * 2. stillValid 校验持有钱袋；
 * 3. 单取与 Shift 批量取币扣款全部收归服务端原子事务，单次同步并立刻刷新虚拟槽 1~3；
 * 4. 关闭菜单清空虚拟槽 1~3 防止残留序列化进 NBT；
 * 5. onPlayerTick 仅服务端脏检查更新。
 */
@Mixin(CoinPouchGuiMenu.class)
public abstract class CoinPouchGuiMenuMixin extends AbstractContainerMenu {
    @Shadow(remap = false)
    @Final
    public Level world;

    @Shadow(remap = false)
    @Final
    public Player entity;

    @Shadow(remap = false)
    private Supplier<Boolean> boundItemMatcher;

    protected CoinPouchGuiMenuMixin(@Nullable MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            if (IterContainerHelper.isLockedPortableSlotClick(this, slotId, button, clickType, player, IterRpgModItems.COIN_POUCH.get())) {
                return;
            }
            if (slotId >= 1 && slotId <= 3 && !IterContainerHelper.canTakeCoinSlot(player, slotId)) {
                if (!player.level().isClientSide()) {
                    IterContainerHelper.refreshCoinPouchSlots(player, (CoinPouchGuiMenu) (Object) this);
                }
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validateCoinPouch(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        boolean holding = IterContainerHelper.isHoldingPortableItem(player, IterRpgModItems.COIN_POUCH.get());
        if (holding && this.boundItemMatcher != null) {
            holding = Boolean.TRUE.equals(this.boundItemMatcher.get());
        }
        cir.setReturnValue(holding);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$serverAtomicBulkWithdraw(Player playerIn, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (index >= 1 && index <= 3) {
            if (this.world != null && !this.world.isClientSide()) {
                CoinPouchGuiMenu self = (CoinPouchGuiMenu) (Object) this;
                int maxTake = IterContainerHelper.computeCoinPouchBulkCount(playerIn, index);
                if (maxTake <= 0) {
                    IterContainerHelper.refreshCoinPouchSlots(playerIn, self);
                    cir.setReturnValue(ItemStack.EMPTY);
                    return;
                }
                ItemStack giveStack = IterContainerHelper.createCoinPouchBulkStack(index, maxTake);
                this.moveItemStackTo(giveStack, 4, this.slots.size(), true);
                int moved = maxTake - giveStack.getCount();
                IterContainerHelper.commitCoinPouchBulkDeduction(playerIn, self, index, moved);
            }
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void iterrpgbugfix$clearVirtualSlotsOnClose(Player playerIn, CallbackInfo ci) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            IterContainerHelper.clearCoinPouchVirtualSlots((CoinPouchGuiMenu) (Object) this);
        }
    }

    @Inject(method = "slotChanged", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$serverAuthoritativeCoinTake(int slotid, int ctype, int meta, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (this.world != null && !this.world.isClientSide() && ctype == 1 && slotid >= 1 && slotid <= 3) {
            IterContainerHelper.handleCoinPouchSingleTake(this.entity, (CoinPouchGuiMenu) (Object) this, slotid);
        }
        ci.cancel();
    }

    @Inject(method = "onPlayerTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$serverOnlyCoinPouchTick(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (event != null
                && event.phase == TickEvent.Phase.END
                && event.player instanceof ServerPlayer sp
                && sp.containerMenu instanceof CoinPouchGuiMenu) {
            IterContainerHelper.coinPouchTickServer(sp);
        }
        ci.cancel();
    }
}
