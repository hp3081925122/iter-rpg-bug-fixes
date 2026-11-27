package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.CoinPileTakenProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 为硬币堆单次取出过程补充服务端与余额下限校验。
 */
@Mixin(value = CoinPileTakenProcedure.class, remap = false)
public abstract class CoinPileTakenProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeCoinPileTaken(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeSafeCoinProcedure(entity, 4, false, null);
        ci.cancel();
    }
}
