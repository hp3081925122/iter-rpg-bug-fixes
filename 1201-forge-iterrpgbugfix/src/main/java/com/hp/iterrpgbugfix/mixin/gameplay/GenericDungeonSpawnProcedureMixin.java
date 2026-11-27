package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.GenericDungeonSpawnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复通用地牢生成过程：移除重复 plains 排除、修正随机范围 1..4、安全替换自身、基岩保护与 Optional get/flag=2。
 */
@Mixin(value = GenericDungeonSpawnProcedure.class, remap = false)
public abstract class GenericDungeonSpawnProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleGenericDungeonSpawn(world, x, y, z);
        ci.cancel();
    }
}
