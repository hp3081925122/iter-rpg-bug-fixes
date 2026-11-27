package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.CaltropUsedProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复铁蒺藜投掷逻辑，避免客户端重复消耗并消除专用服崩溃隐患。
 */
@Mixin(value = CaltropUsedProcedure.class, remap = false)
public abstract class CaltropUsedProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$onExecute(LevelAccessor world, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleCaltropUsed(world, entity, itemstack);
        ci.cancel();
    }
}
