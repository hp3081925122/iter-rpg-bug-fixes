package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.EarthSealBrokenProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-35 与 MCR-43：地元素封印破坏改用服务端 sendParticles 替换 350 次空转 addParticle，
 * 并直接广播标准可翻译组件。
 */
@Mixin(value = EarthSealBrokenProcedure.class, remap = false)
public abstract class EarthSealBrokenProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled() && !IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleSealBroken(world, x, y, z, "earth");
    }
}
