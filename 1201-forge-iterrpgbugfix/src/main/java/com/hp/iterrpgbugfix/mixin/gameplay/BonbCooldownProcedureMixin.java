package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.procedures.BonbCooldownProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复炸弹投掷与冷却处理，移除客户端类直接引用并确保仅服务端扣减物品。
 */
@Mixin(value = BonbCooldownProcedure.class, remap = false)
public abstract class BonbCooldownProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleBonbCooldown(entity, itemstack);
        ci.cancel();
    }
}
