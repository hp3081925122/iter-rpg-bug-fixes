package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.DrillMineGeoditeProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10 与 MCR-34：停止晶洞钻机每 2t sendBlockUpdated(3)，并以原生 LootTable 与 IItemHandler
 * 插入替换 10 处 performPrefixedCommand 战利品命令，容器已满时自动溢出掉落避免吞晶洞。
 */
@Mixin(value = DrillMineGeoditeProcedure.class, remap = false)
public abstract class DrillMineGeoditeProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleDrillMineGeodite(world, x, y, z);
    }
}
