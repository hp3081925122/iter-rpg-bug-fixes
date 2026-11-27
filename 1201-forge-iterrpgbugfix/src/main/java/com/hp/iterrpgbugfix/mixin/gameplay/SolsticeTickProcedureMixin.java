package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.SolsticeTickProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复至日剑背包 tick（MCR-22）：仅服务端且存在标签时才读取并复位 CustomModelData。
 */
@Mixin(value = SolsticeTickProcedure.class, remap = false)
public abstract class SolsticeTickProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        if (entity != null && !entity.level().isClientSide() && itemstack != null && !itemstack.isEmpty() && itemstack.hasTag()) {
            if ((!(entity instanceof Player player) || !player.getCooldowns().isOnCooldown(itemstack.getItem()))
                    && IterBugFixHelper.getTagDouble(itemstack, "CustomModelData", 0.0) == 1.0) {
                itemstack.getTag().putInt("CustomModelData", 0);
            }
        }
        ci.cancel();
    }
}
