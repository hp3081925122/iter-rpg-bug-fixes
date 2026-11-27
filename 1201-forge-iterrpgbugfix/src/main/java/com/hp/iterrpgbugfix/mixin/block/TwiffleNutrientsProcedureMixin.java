package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.TwiffleNutrientsProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 TwiffleNutrientsProcedure 仅服务端运行、上限钳制 32.0 并移除纯内部 NBT 的 sendBlockUpdated(3)。
 */
@Mixin(value = TwiffleNutrientsProcedure.class, remap = false)
public abstract class TwiffleNutrientsProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleTwiffleResourceAbsorb(world, x, y, z, "nutrients", IterBlockHelper.TAG_TWIFFLE_FOOD);
    }
}
