package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.SpellReturnLevelProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复法术等级名称返回过程，避免只读阶段调用 getOrCreateTag 污染物品 NBT。
 */
@Mixin(value = SpellReturnLevelProcedure.class, remap = false)
public abstract class SpellReturnLevelProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(ItemStack itemstack, CallbackInfoReturnable<String> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        int level = (int) Math.round(IterBugFixHelper.getTagDouble(itemstack, "level", 0.0D));
        String tier;
        switch (level) {
            case 1 -> tier = "II";
            case 2 -> tier = "III";
            case 3 -> tier = "IV";
            case 4 -> tier = "V";
            default -> tier = "I";
        }
        cir.setReturnValue(tier);
    }
}
