package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.HellArmorSetBonusProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复炼狱元素套加成（MCR-27/MCR-32）：消除药水同步风暴、限定 LivingEntity 防止烧毁战利品、补攻击者归属并分端处理粒子。
 */
@Mixin(value = HellArmorSetBonusProcedure.class, remap = false)
public abstract class HellArmorSetBonusProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        IterGameplayHelper.handleHellArmorSetBonus(world, x, y, z, entity);
        ci.cancel();
    }
}
