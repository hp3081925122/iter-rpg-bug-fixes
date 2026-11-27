package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.procedures.DwarfSpawnProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复矮人生成过程：仅服务端随机分配职业与外观数据。
 */
@Mixin(value = DwarfSpawnProcedure.class, remap = false)
public abstract class DwarfSpawnProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runDwarfSpawn(entity);
        ci.cancel();
    }
}