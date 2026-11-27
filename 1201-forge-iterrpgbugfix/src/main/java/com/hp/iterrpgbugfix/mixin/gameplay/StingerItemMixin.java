package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.item.StingerItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复毒刺弓右键返回 pass 导致拉弓动作异常的问题。
 */
@Mixin(StingerItem.class)
public abstract class StingerItemMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onUse(Level world, Player entity, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        ItemStack stack = entity.getItemInHand(hand);
        entity.startUsingItem(hand);
        cir.setReturnValue(InteractionResultHolder.consume(stack));
    }
}
