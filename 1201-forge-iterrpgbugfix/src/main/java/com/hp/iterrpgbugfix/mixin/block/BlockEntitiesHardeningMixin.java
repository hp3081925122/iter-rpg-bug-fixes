package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.thirdlife.iterrpg.block.entity.ArcaneFlowerSeedsBlockEntity;
import net.thirdlife.iterrpg.block.entity.BigVaseDecoBlockEntity;
import net.thirdlife.iterrpg.block.entity.CruncherBlockEntity;
import net.thirdlife.iterrpg.block.entity.DrillBlockEntity;
import net.thirdlife.iterrpg.block.entity.GiantPhantomChainBlockEntity;
import net.thirdlife.iterrpg.block.entity.GnawerBlockEntity;
import net.thirdlife.iterrpg.block.entity.GoblinSpawnerBlockEntity;
import net.thirdlife.iterrpg.block.entity.GrandSpireSpawnerBlockEntity;
import net.thirdlife.iterrpg.block.entity.GrimLockerBlockEntity;
import net.thirdlife.iterrpg.block.entity.GrimSoultrapBlockEntity;
import net.thirdlife.iterrpg.block.entity.GrimaceTrapBlockEntity;
import net.thirdlife.iterrpg.block.entity.GunpowderBarrelBlockEntity;
import net.thirdlife.iterrpg.block.entity.NetherChestBlockEntity;
import net.thirdlife.iterrpg.block.entity.OfferingAltarTileEntity;
import net.thirdlife.iterrpg.block.entity.PebbleLauncherBlockEntity;
import net.thirdlife.iterrpg.block.entity.RunicGrimstoneActiveBlockEntity;
import net.thirdlife.iterrpg.block.entity.RunicGrimstoneBlockEntity;
import net.thirdlife.iterrpg.block.entity.SmallVaseDecoBlockEntity;
import net.thirdlife.iterrpg.block.entity.SpireSpawnerBlockEntity;
import net.thirdlife.iterrpg.block.entity.TearCatcherBlockEntity;
import net.thirdlife.iterrpg.block.entity.TwiffleBlockBlockEntity;
import net.thirdlife.iterrpg.block.entity.VaseDecoBlockEntity;
import net.thirdlife.iterrpg.block.entity.VoidMawBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-11 与 MCR-43：全面加固全部 23 个容器方块实体：
 * 1. 静态缓存 getSlotsForFace 返回数组，消除每刻 IntStream.range 堆分配；
 * 2. 覆写 invalidateCaps() 释放全部 SidedInvWrapper 能力，防止区块卸载时内存泄漏；
 * 3. 对全部 15 个 0 槽伪容器与 4 个无界面隐藏槽位容器阻断 ITEM_HANDLER 能力与漏斗存取，彻底堵死静默吞物；
 * 4. 限制 GrimLockerBlockEntity 仅允许漏斗从槽 2 抽取成品空瓶，防止抽空燃料与待修装备；
 * 5. 将全部 23 个方块实体的 getDefaultName() 与 getDisplayName() 统一本地化为 block.iter_rpg.<id>。
 */
@Mixin({
        ArcaneFlowerSeedsBlockEntity.class,
        BigVaseDecoBlockEntity.class,
        CruncherBlockEntity.class,
        DrillBlockEntity.class,
        GiantPhantomChainBlockEntity.class,
        GnawerBlockEntity.class,
        GoblinSpawnerBlockEntity.class,
        GrandSpireSpawnerBlockEntity.class,
        GrimLockerBlockEntity.class,
        GrimSoultrapBlockEntity.class,
        GrimaceTrapBlockEntity.class,
        GunpowderBarrelBlockEntity.class,
        NetherChestBlockEntity.class,
        OfferingAltarTileEntity.class,
        PebbleLauncherBlockEntity.class,
        RunicGrimstoneActiveBlockEntity.class,
        RunicGrimstoneBlockEntity.class,
        SmallVaseDecoBlockEntity.class,
        SpireSpawnerBlockEntity.class,
        TearCatcherBlockEntity.class,
        TwiffleBlockBlockEntity.class,
        VaseDecoBlockEntity.class,
        VoidMawBlockEntity.class
})
public abstract class BlockEntitiesHardeningMixin extends RandomizableContainerBlockEntity {

    @Unique
    private static final int[] ITERRPGBUGFIX_EMPTY_SLOTS = new int[0];

    @Unique
    private static final int[] ITERRPGBUGFIX_THREE_SLOTS = new int[]{0, 1, 2};

    @Unique
    private static final int[] ITERRPGBUGFIX_NINE_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};

    @Shadow(remap = false)
    private LazyOptional<? extends IItemHandler>[] handlers;

    protected BlockEntitiesHardeningMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Unique
    private boolean iterrpgbugfix$isBlockedPseudoContainer() {
        Object self = this;
        return !(self instanceof GnawerBlockEntity
                || self instanceof GrimLockerBlockEntity
                || self instanceof NetherChestBlockEntity
                || self instanceof VoidMawBlockEntity);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        if (this.handlers != null) {
            for (LazyOptional<? extends IItemHandler> handler : this.handlers) {
                if (handler != null) {
                    handler.invalidate();
                }
            }
        }
    }

    @Inject(method = "getSlotsForFace", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$cachedSlotsForFace(Direction side, CallbackInfoReturnable<int[]> cir) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        Object self = this;
        if (self instanceof NetherChestBlockEntity) {
            cir.setReturnValue(ITERRPGBUGFIX_NINE_SLOTS);
        } else if (self instanceof GnawerBlockEntity
                || self instanceof GrimLockerBlockEntity
                || self instanceof VoidMawBlockEntity) {
            cir.setReturnValue(ITERRPGBUGFIX_THREE_SLOTS);
        } else {
            // 全部 15 个 0 槽伪容器与 4 个无 GUI 隐藏槽位容器返回空数组
            cir.setReturnValue(ITERRPGBUGFIX_EMPTY_SLOTS);
        }
    }

    @Inject(method = "canPlaceItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$blockPseudoContainerInsert(
            int index,
            ItemStack stack,
            @Nullable Direction direction,
            CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && iterrpgbugfix$isBlockedPseudoContainer()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canTakeItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$guardExtractThroughFace(
            int index,
            ItemStack stack,
            Direction direction,
            CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        if (iterrpgbugfix$isBlockedPseudoContainer()) {
            cir.setReturnValue(false);
        } else if ((Object) this instanceof GrimLockerBlockEntity) {
            // 仅允许漏斗从槽 2 抽取产出玻璃瓶，禁止抽空槽 0 燃料与槽 1 待修装备
            cir.setReturnValue(index == 2);
        }
    }

    @Inject(method = "getCapability", at = @At("HEAD"), cancellable = true, remap = false)
    private <T> void iterrpgbugfix$hidePseudoContainerCapability(
            Capability<T> capability,
            @Nullable Direction facing,
            CallbackInfoReturnable<LazyOptional<T>> cir) {
        if (IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()
                && capability == ForgeCapabilities.ITEM_HANDLER
                && iterrpgbugfix$isBlockedPseudoContainer()) {
            cir.setReturnValue(LazyOptional.empty());
        }
    }

    @Inject(method = "getDefaultName", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$localizeDefaultName(CallbackInfoReturnable<Component> cir) {
        if (IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            cir.setReturnValue(Component.translatable(this.getBlockState().getBlock().getDescriptionId()));
        }
    }

    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$localizeDisplayName(CallbackInfoReturnable<Component> cir) {
        if (IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            Component custom = this.getCustomName();
            cir.setReturnValue(custom != null
                    ? custom
                    : Component.translatable(this.getBlockState().getBlock().getDescriptionId()));
        }
    }
}
