package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ZapHitProcedure;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复电弧命中过程：服务端守卫、归属伤害并排除电击发射者自身。
 */
@Mixin(value = ZapHitProcedure.class, remap = false)
public abstract class ZapHitProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iter$fix(LevelAccessor world, Entity target, Entity proj, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterEntityAiHelper.runZapHit(world, target, proj);
        ci.cancel();
    }
}