package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.procedures.EtherbrewEffectProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复以太酿剂效果（MCR-23）：仅服务端、钳制过载 >= 0 并直接对注册物品加冷却，根除最后一瓶空气冷却漏洞。
 */
@Mixin(value = EtherbrewEffectProcedure.class, remap = false)
public abstract class EtherbrewEffectProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleEtherPotionEffect(entity, IterRpgModItems.ETHERBREW.get(), 50.0, 0.15, 250);
        ci.cancel();
    }
}
