package com.hp.iterrpgbugfix.mixin.gameplay;

import com.google.common.collect.Iterables;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.item.WaterArmorItem;
import net.thirdlife.iterrpg.procedures.ElementalToolMendProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复水元素胸甲遗漏自动修复的问题。
 */
@Mixin(WaterArmorItem.Chestplate.class)
public abstract class WaterArmorChestplateMixin {

    @Inject(method = "inventoryTick", at = @At("TAIL"))
    private void iterrpgbugfix$mendChestplate(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled() || world.isClientSide()) {
            return;
        }
        if (entity instanceof Player player && Iterables.contains(player.getArmorSlots(), itemstack)) {
            ElementalToolMendProcedure.execute(entity, itemstack);
        }
    }
}
