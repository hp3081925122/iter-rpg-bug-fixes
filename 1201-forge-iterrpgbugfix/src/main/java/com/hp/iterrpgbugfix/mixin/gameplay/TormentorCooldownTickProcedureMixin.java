package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.TormentorCooldownTickProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复折磨者背包 tick（MCR-22）：仅在已有标签且 cooldown > 0 时递减，彻底避免向干净武器写空 NBT。
 */
@Mixin(value = TormentorCooldownTickProcedure.class, remap = false)
public abstract class TormentorCooldownTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        if (itemstack != null && !itemstack.isEmpty() && itemstack.hasTag()) {
            double cd = IterBugFixHelper.getTagDouble(itemstack, "cooldown", 0.0);
            if (cd > 0.0) {
                itemstack.getTag().putDouble("cooldown", Math.max(0.0, cd - 1.0));
            }
        }
        ci.cancel();
    }
}
