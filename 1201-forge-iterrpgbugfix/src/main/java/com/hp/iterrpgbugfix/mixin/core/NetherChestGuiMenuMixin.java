package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.thirdlife.iterrpg.block.entity.NetherChestBlockEntity;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 加固下界箱容器菜单：
 * 1. 支持下界包裹跨维远程打开时安全绑定目标维度的 NetherChestBlockEntity；
 * 2. 加固 stillValid，常规打开校验方块与交互距离，远程打开校验目标箱子仍在已加载区块且玩家持有下界包裹（MCR-13）。
 */
@Mixin(NetherChestGuiMenu.class)
public abstract class NetherChestGuiMenuMixin extends AbstractContainerMenu {
    protected NetherChestGuiMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow(remap = false)
    private ContainerLevelAccess access;

    @Shadow(remap = false)
    private BlockEntity boundBlockEntity;

    @Unique
    private boolean iterrpgbugfix$remoteOpened = false;

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"
            )
    )
    private BlockEntity iterrpgbugfix$bindRemoteNetherChest(Level level, BlockPos pos) {
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            NetherChestBlockEntity remote = IterContainerHelper.pollPendingRemoteNetherChest();
            if (remote != null) {
                this.iterrpgbugfix$remoteOpened = true;
                if (remote.getLevel() != null) {
                    this.access = ContainerLevelAccess.create(remote.getLevel(), remote.getBlockPos());
                }
                return remote;
            }
        }
        return level.getBlockEntity(pos);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validateNetherChest(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        if (this.iterrpgbugfix$remoteOpened) {
            boolean valid = this.boundBlockEntity != null
                    && !this.boundBlockEntity.isRemoved()
                    && this.boundBlockEntity.getLevel() != null
                    && this.boundBlockEntity.getLevel().isLoaded(this.boundBlockEntity.getBlockPos())
                    && this.boundBlockEntity.getLevel().getBlockState(this.boundBlockEntity.getBlockPos()).is(IterRpgModBlocks.NETHER_CHEST.get())
                    && IterContainerHelper.isHoldingPortableItem(player, IterRpgModItems.NETHER_BUNDLE.get());
            cir.setReturnValue(valid);
            return;
        }
        cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.NETHER_CHEST.get()));
    }
}
