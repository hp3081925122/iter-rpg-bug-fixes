package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.item.BloodbranchItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复血枝弓右键返回 pass 并在松手施放时正确扣除耐久。
 */
@Mixin(BloodbranchItem.class)
public abstract class BloodbranchItemMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onUse(Level world, Player entity, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        ItemStack stack = entity.getItemInHand(hand);
        entity.startUsingItem(hand);
        cir.setReturnValue(InteractionResultHolder.consume(stack));
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onReleaseUsing(ItemStack itemstack, Level world, LivingEntity entity, int timeLeft, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleBloodbranchRelease(itemstack, world, entity);
        ci.cancel();
    }
}
