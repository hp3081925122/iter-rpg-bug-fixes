package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-63：MCreator 生成的方块容器菜单在构造完成后未以 ServerPlayer 上下文调用
 * RandomizableContainerBlockEntity#unpackLootTable(serverPlayer)，导致后续槽位同步触发
 * unpackLootTable(null) 而丢失玩家与幸运上下文（含 monolith_middle.nbt 中的 grim_locker）。
 * 本 Mixin 统一覆盖全部 5 个方块绑定容器菜单，在构造尾部以当前服务端玩家安全解包容器战利品表。
 */
@Mixin({
        ArcanistTableGuiMenu.class,
        GnawerGuiMenu.class,
        GrimLockerGuiMenu.class,
        NetherChestGuiMenu.class,
        VoidMawGuiMenu.class
})
public abstract class BlockContainerLootUnpackMixin {

    @Shadow(remap = false)
    public Level world;

    @Shadow(remap = false)
    public Player entity;

    @Shadow(remap = false)
    public int x;

    @Shadow(remap = false)
    public int y;

    @Shadow(remap = false)
    public int z;

    @Shadow(remap = false)
    private BlockEntity boundBlockEntity;

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/FriendlyByteBuf;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void iterrpgbugfix$unpackBoundContainerLoot(
            int id,
            Inventory inv,
            FriendlyByteBuf extraData,
            CallbackInfo ci) {
        if (this.boundBlockEntity != null || extraData != null) {
            IterContainerHelper.unpackContainerLootForPlayer(
                    this.world,
                    this.boundBlockEntity,
                    this.x,
                    this.y,
                    this.z,
                    this.entity
            );
        }
    }
}
