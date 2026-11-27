package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.procedures.EtherbloomDecoctionEffectProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复以太花煎剂效果（MCR-23）：仅服务端、钳制过载 >= 0 并直接对注册物品加冷却，根除最后一瓶给空气加冷却。
 */
@Mixin(value = EtherbloomDecoctionEffectProcedure.class, remap = false)
public abstract class EtherbloomDecoctionEffectProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleEtherPotionEffect(entity, IterRpgModItems.ETHERBLOOM_DECOCTION.get(), 25.0, 0.125, 250);
        ci.cancel();
    }
}
