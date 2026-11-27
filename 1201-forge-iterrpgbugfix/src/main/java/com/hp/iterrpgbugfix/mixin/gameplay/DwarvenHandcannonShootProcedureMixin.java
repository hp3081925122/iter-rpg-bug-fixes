package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.DwarvenHandcannonShootProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复矮人手炮射击过程，避免无弹药或未知弹药空扣耐久并消除客户端崩溃隐患。
 */
@Mixin(value = DwarvenHandcannonShootProcedure.class, remap = false)
public abstract class DwarvenHandcannonShootProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(
        LevelAccessor world,
        double x,
        double y,
        double z,
        Entity entity,
        ItemStack itemstack,
        CallbackInfo ci
    ) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleDwarvenHandcannonShoot(world, x, y, z, entity, itemstack);
        ci.cancel();
    }
}
