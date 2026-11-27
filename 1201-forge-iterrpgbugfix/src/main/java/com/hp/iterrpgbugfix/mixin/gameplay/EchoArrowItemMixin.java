package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.item.EchoArrowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复回声箭挖掘速度为 0 导致手持无法破坏方块的问题。
 */
@Mixin(EchoArrowItem.class)
public abstract class EchoArrowItemMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onGetDestroySpeed(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }
}
