package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.MobmorphTurnProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 Mobmorph 变身过程：增加服务端与幂等锁、移除 7 种普通怪永久持久化、修复 PRISMAULER 判空 NPE 并改用 Optional get/flag=2。
 */
@Mixin(value = MobmorphTurnProcedure.class, remap = false)
public abstract class MobmorphTurnProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleMobmorphTurn(world, x, y, z, entity);
        ci.cancel();
    }
}
