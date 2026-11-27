package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SpiderEggMagicHatchProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-01：蜘蛛卵魔法孵化补齐服务端与 queueServerWork 回调内的 isLoaded 区块加载守卫。
 */
@Mixin(value = SpiderEggMagicHatchProcedure.class, remap = false)
public abstract class SpiderEggMagicHatchProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleSpiderEggMagicHatch(world, x, y, z);
    }
}
