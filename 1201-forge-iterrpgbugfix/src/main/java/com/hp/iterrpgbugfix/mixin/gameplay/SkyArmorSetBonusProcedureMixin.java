package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.SkyArmorSetBonusProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复天空元素套落地重置（MCR-22）：仅服务端且 cooldown 不为 0 时归零，绝不污染空物品栈或每 tick 脏写 NBT。
 */
@Mixin(value = SkyArmorSetBonusProcedure.class, remap = false)
public abstract class SkyArmorSetBonusProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        if (entity instanceof Player player && !player.level().isClientSide() && player.onGround()) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!chest.isEmpty() && chest.hasTag() && IterBugFixHelper.getTagDouble(chest, "cooldown", 0.0) != 0.0) {
                chest.getTag().putDouble("cooldown", 0.0);
            }
        }
        ci.cancel();
    }
}
