package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.PebbleheadEntity;
import net.thirdlife.iterrpg.entity.RockProjectileEntity;
import net.thirdlife.iterrpg.procedures.PebbleheadHitProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 P0（MCR-21 / MCR-29）：PebbleheadEntity#hurt 未放行 BYPASSES_INVULNERABILITY，
 * 且 PebbleheadHitProcedure 对无直接实体的伤害来源（/kill、虚空、岩浆等）全部返回 false 导致无法杀死。
 */
@Mixin(PebbleheadEntity.class)
public abstract class PebbleheadEntityMixin extends PathfinderMob {
    protected PebbleheadEntityMixin(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void iter$allowBypassInvulnerability(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()
                && source != null
                && source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            cir.setReturnValue(super.hurt(source, amount));
        }
    }

    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/PebbleheadHitProcedure;execute(Lnet/minecraft/world/entity/Entity;)Z",
                    remap = false
            )
    )
    private boolean iter$allowNullImmediateSource(Entity immediateSource) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return PebbleheadHitProcedure.execute(immediateSource);
        }
        // 仅拦截友军发射的石子投射物，放行无直接实体的常规伤害
        return !(immediateSource instanceof RockProjectileEntity);
    }
}
