package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraftforge.event.level.BlockEvent;
import net.thirdlife.iterrpg.procedures.SpawnerFragmentDropProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复刷怪笼碎片掉落：仅生存模式、正确工具、无精准采集且开启 doTileDrops 时掉落。
 */
@Mixin(value = SpawnerFragmentDropProcedure.class, remap = false)
public abstract class SpawnerFragmentDropProcedureMixin {

    @Inject(method = "onBlockBreak", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onBlockBreak(BlockEvent.BreakEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleSpawnerFragmentDrop(event);
        ci.cancel();
    }
}
