package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterTradeHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复矮人交易菜单：
 * 1. stillValid 校验矮人存活且距玩家不超过 8 格（MCR-13）；
 * 2. quickMoveStack 搬运商品槽 0~4 前强制校验 mayPickup，封堵 0 硬币 Shift+左键白嫖；
 * 3. slotChanged 扣款与减库存全部收归服务端原子执行，根除 MCR-56 屏蔽发包刷物；
 * 4. onPlayerTick 仅服务端脏检查更新，消除 100 包/秒同步风暴。
 */
@Mixin(TradingScreenMenu.class)
public abstract class TradingScreenMenuMixin {
    @Shadow(remap = false)
    @Final
    public Level world;

    @Shadow(remap = false)
    @Final
    public Player entity;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validateTradingDwarf(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterTradeHelper.isTradingMenuValid(this.world, player));
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$guardQuickMoveTradeSlot(Player playerIn, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (index >= 0 && index < 5) {
            AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
            if (index >= self.slots.size()) {
                cir.setReturnValue(ItemStack.EMPTY);
                return;
            }
            Slot slot = self.slots.get(index);
            if (slot == null || !slot.hasItem() || !slot.mayPickup(playerIn)) {
                cir.setReturnValue(ItemStack.EMPTY);
            }
        }
    }

    @Inject(method = "slotChanged", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$serverAuthoritativeSlotChanged(int slotid, int ctype, int meta, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (this.world != null && !this.world.isClientSide() && ctype == 1 && slotid >= 0 && slotid < 5) {
            IterTradeHelper.executeServerTradeTake(this.world, this.entity, slotid + 1);
        }
        ci.cancel();
    }

    @Inject(method = "onPlayerTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$serverOnlyTradeTick(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (event != null
                && event.phase == TickEvent.Phase.END
                && event.player instanceof ServerPlayer sp
                && sp.containerMenu instanceof TradingScreenMenu) {
            IterTradeHelper.syncTradeMenuSlots(sp.level(), sp);
        }
        ci.cancel();
    }
}
