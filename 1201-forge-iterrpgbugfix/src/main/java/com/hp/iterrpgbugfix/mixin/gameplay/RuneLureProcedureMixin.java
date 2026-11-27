package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.RuneLureProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复元素符文诱怪（MCR-03/MCR-04）：仅服务端每 20 tick 采样一次、通过 S2C 网络包播放图腾动画、修正 lure 归零逻辑并删除无效群系标签。
 */
@Mixin(value = RuneLureProcedure.class, remap = false)
public abstract class RuneLureProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleRuneLure(world, x, y, z, entity, itemstack);
        ci.cancel();
    }
}
