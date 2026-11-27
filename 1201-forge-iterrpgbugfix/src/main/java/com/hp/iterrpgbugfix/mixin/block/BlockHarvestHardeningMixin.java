package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.thirdlife.iterrpg.block.AbyssQuartzBlock;
import net.thirdlife.iterrpg.block.AbyssquartzBlockBlock;
import net.thirdlife.iterrpg.block.AirRunestoneBlock;
import net.thirdlife.iterrpg.block.AmetrineBlockBlock;
import net.thirdlife.iterrpg.block.AmetrineBricksBlock;
import net.thirdlife.iterrpg.block.ArthropodCatacombsGenBlockBlock;
import net.thirdlife.iterrpg.block.BarrierProjectorBlock;
import net.thirdlife.iterrpg.block.BlackstoneGeoditeBlock;
import net.thirdlife.iterrpg.block.ChargedGrimstoneBricksBlock;
import net.thirdlife.iterrpg.block.ChiseledGrimstoneBricksBlock;
import net.thirdlife.iterrpg.block.CobbledObscuriteBlock;
import net.thirdlife.iterrpg.block.CompactedSorrowsealedBlock;
import net.thirdlife.iterrpg.block.ComponentDepositBlock;
import net.thirdlife.iterrpg.block.CrackedDwarvenBricksBlock;
import net.thirdlife.iterrpg.block.CrackedGrimstoneBricksBlock;
import net.thirdlife.iterrpg.block.CrackedHivestoneBlock;
import net.thirdlife.iterrpg.block.CrumblingHivestoneBlock;
import net.thirdlife.iterrpg.block.CruncherBlock;
import net.thirdlife.iterrpg.block.CutHivestoneBlock;
import net.thirdlife.iterrpg.block.DeepslateGeoditeBlock;
import net.thirdlife.iterrpg.block.DrillBlock;
import net.thirdlife.iterrpg.block.DwarvenBricksBlock;
import net.thirdlife.iterrpg.block.DwarvenBricksSlabBlock;
import net.thirdlife.iterrpg.block.DwarvenBricksStairsBlock;
import net.thirdlife.iterrpg.block.DwarvenBricksWallBlock;
import net.thirdlife.iterrpg.block.DwarvenChiseledBricksBlock;
import net.thirdlife.iterrpg.block.DwarvenPillarBlock;
import net.thirdlife.iterrpg.block.EarthRunestoneBlock;
import net.thirdlife.iterrpg.block.ElementalControllerBlock;
import net.thirdlife.iterrpg.block.EndstoneGeoditeBlock;
import net.thirdlife.iterrpg.block.FireRunestoneBlock;
import net.thirdlife.iterrpg.block.GenericDungeonGenBlockBlock;
import net.thirdlife.iterrpg.block.GeoditeBlock;
import net.thirdlife.iterrpg.block.GoblinDungeonGenBlock;
import net.thirdlife.iterrpg.block.GobsteelBlockBlock;
import net.thirdlife.iterrpg.block.GrimKeyholeBlock;
import net.thirdlife.iterrpg.block.GrimLockerBlock;
import net.thirdlife.iterrpg.block.GrimSoultrapBlock;
import net.thirdlife.iterrpg.block.GrimstoneBlock;
import net.thirdlife.iterrpg.block.GrimstoneBricksBlock;
import net.thirdlife.iterrpg.block.GrimstoneBricksSlabBlock;
import net.thirdlife.iterrpg.block.GrimstoneBricksStairsBlock;
import net.thirdlife.iterrpg.block.GrimstoneBricksWallBlock;
import net.thirdlife.iterrpg.block.GrimstoneSlabBlock;
import net.thirdlife.iterrpg.block.HivestoneBlock;
import net.thirdlife.iterrpg.block.HivestoneSlabBlock;
import net.thirdlife.iterrpg.block.HivestoneStairsBlock;
import net.thirdlife.iterrpg.block.HivestoneWallBlock;
import net.thirdlife.iterrpg.block.InfestedHivestoneBlock;
import net.thirdlife.iterrpg.block.MagmanumBlockBlock;
import net.thirdlife.iterrpg.block.MagmanumOreBlock;
import net.thirdlife.iterrpg.block.MonolithBricksBlock;
import net.thirdlife.iterrpg.block.MonolithBricksSlabBlock;
import net.thirdlife.iterrpg.block.MonolithBricksStairsBlock;
import net.thirdlife.iterrpg.block.MonolithBricksWallBlock;
import net.thirdlife.iterrpg.block.MonolithDoorBlock;
import net.thirdlife.iterrpg.block.MonolithDoorStarterBlock;
import net.thirdlife.iterrpg.block.MonolithSlabBlock;
import net.thirdlife.iterrpg.block.MonolithStairsBlock;
import net.thirdlife.iterrpg.block.MonolithStoneBlock;
import net.thirdlife.iterrpg.block.MonolithWallBlock;
import net.thirdlife.iterrpg.block.NetherChestBlock;
import net.thirdlife.iterrpg.block.NetherrackGeoditeBlock;
import net.thirdlife.iterrpg.block.ObscuriteBlock;
import net.thirdlife.iterrpg.block.OfferingAltarBlock;
import net.thirdlife.iterrpg.block.PebbleLauncherBlock;
import net.thirdlife.iterrpg.block.PolishedGrimstoneBlock;
import net.thirdlife.iterrpg.block.PolishedGrimstoneSlabBlock;
import net.thirdlife.iterrpg.block.PolishedGrimstoneStairsBlock;
import net.thirdlife.iterrpg.block.PolishedGrimstoneWallBlock;
import net.thirdlife.iterrpg.block.RunicGrimstoneActiveBlock;
import net.thirdlife.iterrpg.block.RunicGrimstoneBlock;
import net.thirdlife.iterrpg.block.RunicHivestoneBlock;
import net.thirdlife.iterrpg.block.SanguarnetBlockBlock;
import net.thirdlife.iterrpg.block.SanguarnetOreBlock;
import net.thirdlife.iterrpg.block.SilkyHivestoneBlock;
import net.thirdlife.iterrpg.block.SmoothMonolithStairsBlock;
import net.thirdlife.iterrpg.block.SmoothMonolithStoneBlock;
import net.thirdlife.iterrpg.block.SmoothMonolithStoneSlabBlock;
import net.thirdlife.iterrpg.block.SmoothMonolithStoneWallBlock;
import net.thirdlife.iterrpg.block.SorrowSpireGenBlockBlock;
import net.thirdlife.iterrpg.block.TearCatcherBlock;
import net.thirdlife.iterrpg.block.VoidRunestoneBlock;
import net.thirdlife.iterrpg.block.WaterRunestoneBlock;
import net.thirdlife.iterrpg.block.WeavedHivestoneBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-08：移除全部 85 个方块的硬编码 PickaxeItem / TieredItem 挖掘门控，
 * 统一委托给 ForgeHooks.isCorrectToolForDrops，全面兼容匠魂、Tetra 等第三方模块化工具。
 */
@Mixin(value = {
        AbyssQuartzBlock.class,
        AbyssquartzBlockBlock.class,
        AirRunestoneBlock.class,
        AmetrineBlockBlock.class,
        AmetrineBricksBlock.class,
        ArthropodCatacombsGenBlockBlock.class,
        BarrierProjectorBlock.class,
        BlackstoneGeoditeBlock.class,
        ChargedGrimstoneBricksBlock.class,
        ChiseledGrimstoneBricksBlock.class,
        CobbledObscuriteBlock.class,
        CompactedSorrowsealedBlock.class,
        ComponentDepositBlock.class,
        CrackedDwarvenBricksBlock.class,
        CrackedGrimstoneBricksBlock.class,
        CrackedHivestoneBlock.class,
        CrumblingHivestoneBlock.class,
        CruncherBlock.class,
        CutHivestoneBlock.class,
        DeepslateGeoditeBlock.class,
        DrillBlock.class,
        DwarvenBricksBlock.class,
        DwarvenBricksSlabBlock.class,
        DwarvenBricksStairsBlock.class,
        DwarvenBricksWallBlock.class,
        DwarvenChiseledBricksBlock.class,
        DwarvenPillarBlock.class,
        EarthRunestoneBlock.class,
        ElementalControllerBlock.class,
        EndstoneGeoditeBlock.class,
        FireRunestoneBlock.class,
        GenericDungeonGenBlockBlock.class,
        GeoditeBlock.class,
        GoblinDungeonGenBlock.class,
        GobsteelBlockBlock.class,
        GrimKeyholeBlock.class,
        GrimLockerBlock.class,
        GrimSoultrapBlock.class,
        GrimstoneBlock.class,
        GrimstoneBricksBlock.class,
        GrimstoneBricksSlabBlock.class,
        GrimstoneBricksStairsBlock.class,
        GrimstoneBricksWallBlock.class,
        GrimstoneSlabBlock.class,
        HivestoneBlock.class,
        HivestoneSlabBlock.class,
        HivestoneStairsBlock.class,
        HivestoneWallBlock.class,
        InfestedHivestoneBlock.class,
        MagmanumBlockBlock.class,
        MagmanumOreBlock.class,
        MonolithBricksBlock.class,
        MonolithBricksSlabBlock.class,
        MonolithBricksStairsBlock.class,
        MonolithBricksWallBlock.class,
        MonolithDoorBlock.class,
        MonolithDoorStarterBlock.class,
        MonolithSlabBlock.class,
        MonolithStairsBlock.class,
        MonolithStoneBlock.class,
        MonolithWallBlock.class,
        NetherChestBlock.class,
        NetherrackGeoditeBlock.class,
        ObscuriteBlock.class,
        OfferingAltarBlock.class,
        PebbleLauncherBlock.class,
        PolishedGrimstoneBlock.class,
        PolishedGrimstoneSlabBlock.class,
        PolishedGrimstoneStairsBlock.class,
        PolishedGrimstoneWallBlock.class,
        RunicGrimstoneActiveBlock.class,
        RunicGrimstoneBlock.class,
        RunicHivestoneBlock.class,
        SanguarnetBlockBlock.class,
        SanguarnetOreBlock.class,
        SilkyHivestoneBlock.class,
        SmoothMonolithStairsBlock.class,
        SmoothMonolithStoneBlock.class,
        SmoothMonolithStoneSlabBlock.class,
        SmoothMonolithStoneWallBlock.class,
        SorrowSpireGenBlockBlock.class,
        TearCatcherBlock.class,
        VoidRunestoneBlock.class,
        WaterRunestoneBlock.class,
        WeavedHivestoneBlock.class
}, remap = false)
public abstract class BlockHarvestHardeningMixin {

    @Inject(method = "canHarvestBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$useStandardHarvestCheck(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Player player,
            CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        if (player == null) {
            cir.setReturnValue(!state.requiresCorrectToolForDrops());
            return;
        }
        cir.setReturnValue(ForgeHooks.isCorrectToolForDrops(state, player));
    }
}
