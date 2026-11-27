package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SorrowSpireSpawnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复哀悼尖塔生成过程：服务端守卫、Optional get 加载、flag=2 放置与基岩底高保护。
 */
@Mixin(value = SorrowSpireSpawnProcedure.class, remap = false)
public abstract class SorrowSpireSpawnProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleSorrowSpireSpawn(world, x, y, z);
        ci.cancel();
    }
}
