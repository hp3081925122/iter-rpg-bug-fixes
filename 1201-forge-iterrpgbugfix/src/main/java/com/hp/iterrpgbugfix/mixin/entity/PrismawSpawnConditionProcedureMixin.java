package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.PrismawSpawnConditionProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复棱晶哨卫刷怪条件：按具体实体类单次扫描并移除无效排序。
 */
@Mixin(value = PrismawSpawnConditionProcedure.class, remap = false)
public abstract class PrismawSpawnConditionProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        cir.setReturnValue(IterEntityAiHelper.checkPrismawSpawn(world, x, y, z));
    }
}