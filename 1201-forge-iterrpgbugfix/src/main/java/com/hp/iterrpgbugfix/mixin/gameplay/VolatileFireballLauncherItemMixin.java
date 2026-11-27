package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.thirdlife.iterrpg.item.VolatileFireballLauncherItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复易爆火球发射器缺少使用时长导致无法发射、挖掘速度为 0 以及双倍扣耐久问题。
 */
@Mixin(VolatileFireballLauncherItem.class)
public abstract class VolatileFireballLauncherItemMixin extends Item {

    private VolatileFireballLauncherItemMixin(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        if (IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return 72000;
        }
        return super.getUseDuration(stack);
    }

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
        IterGameplayHelper.handleVolatileFireballUseTick(world, entity, itemstack);
        ci.cancel();
    }
}
