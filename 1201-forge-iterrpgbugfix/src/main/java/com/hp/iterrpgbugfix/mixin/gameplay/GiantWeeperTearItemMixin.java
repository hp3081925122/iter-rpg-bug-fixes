package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.item.GiantWeeperTearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复巨型哭泣之泪挖掘速度为 0 及自耗弹药导致双倍扣耐久的问题。
 */
@Mixin(GiantWeeperTearItem.class)
public abstract class GiantWeeperTearItemMixin {

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onGetDestroySpeed(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$onUseTick(Level world, LivingEntity entity, ItemStack itemstack, int count, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleGiantWeeperTearUseTick(world, entity, itemstack);
        ci.cancel();
    }
}
