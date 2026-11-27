package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GoblinSpawnerRepopulateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10 与 MCR-32：移除哥布林刷怪笼冷却期每 1t sendBlockUpdated(3) 风暴，
 * 以定向 Player 与哥布林三类实体计数替代 96³ 全实体排序，并尊重和平模式。
 */
@Mixin(value = GoblinSpawnerRepopulateProcedure.class, remap = false)
public abstract class GoblinSpawnerRepopulateProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleGoblinSpawner(world, x, y, z);
    }
}
