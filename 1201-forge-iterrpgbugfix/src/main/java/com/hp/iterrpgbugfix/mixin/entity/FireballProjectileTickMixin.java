package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.entity.FireballProjectileProjectileEntity;
import net.thirdlife.iterrpg.procedures.FireballParticleProjectileProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 P0（MCR-19）：FireballProjectileProjectileEntity#tick 误将 this.getOwner() 传入
 * FireballParticleProjectileProcedure，导致发射者进水时被服务端直接 discard() 删除本体。
 */
@Mixin(FireballProjectileProjectileEntity.class)
public abstract class FireballProjectileTickMixin extends AbstractArrow {
    protected FireballProjectileTickMixin(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/FireballParticleProjectileProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
                    remap = false
            )
    )
    private void iter$passSelfInsteadOfOwner(LevelAccessor world, double x, double y, double z, Entity wrongEntity) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            FireballParticleProjectileProcedure.execute(world, x, y, z, this);
        } else {
            FireballParticleProjectileProcedure.execute(world, x, y, z, wrongEntity);
        }
    }
}
