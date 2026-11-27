package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.RunicGrimstoneDeactivateProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10：彻底消除激活态符文暗岩贴近岩浆块时 64<->63 稳态震荡与每 4t 最多 7 次 sendBlockUpdated(3) 风暴，
 * 并在供能移除后沿充能梯度平稳衰减至未激活态。
 */
@Mixin(value = RunicGrimstoneDeactivateProcedure.class, remap = false)
public abstract class RunicGrimstoneDeactivateProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleRunicGrimstoneDeactivate(world, x, y, z);
    }
}
