package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.thirdlife.iterrpg.block.AirSealBlock;
import net.thirdlife.iterrpg.block.EarthSealBlock;
import net.thirdlife.iterrpg.block.FireSealBlock;
import net.thirdlife.iterrpg.block.MagmanumOreBlock;
import net.thirdlife.iterrpg.block.VoidSealBlock;
import net.thirdlife.iterrpg.block.WaterSealBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 MCR-10：将 6 个纯粒子特效方块（MagmanumOreBlock 与 5 个元素封印方块）的 scheduleTick 间隔
 * 从 1~2 tick 降频至 10 tick，保留粒子视觉效果的同时降低 5~10 倍服务端调度与发包开销。
 */
@Mixin({
        MagmanumOreBlock.class,
        AirSealBlock.class,
        EarthSealBlock.class,
        FireSealBlock.class,
        VoidSealBlock.class,
        WaterSealBlock.class
})
public abstract class ParticleBlockScheduleThrottleMixin {

    @Redirect(
            method = "onPlace",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void iterrpgbugfix$throttleInitialSchedule(Level level, BlockPos pos, Block block, int delay) {
        int interval = IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() ? 10 : delay;
        level.scheduleTick(pos, block, interval);
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"
            )
    )
    private void iterrpgbugfix$throttleRepeatSchedule(ServerLevel level, BlockPos pos, Block block, int delay) {
        int interval = IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() ? 10 : delay;
        level.scheduleTick(pos, block, interval);
    }
}
