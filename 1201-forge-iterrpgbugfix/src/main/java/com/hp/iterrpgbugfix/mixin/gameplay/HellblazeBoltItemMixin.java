package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.item.HellblazeBoltItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复狱焰弩箭挖掘速度为 0 导致手持无法破坏方块的问题。
 */
@Mixin(HellblazeBoltItem.class)
public abstract class HellblazeBoltItemMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onGetDestroySpeed(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }
}
