package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.entity.HomingZapEntity;
import net.thirdlife.iterrpg.init.IterRpgModParticleTypes;
import net.thirdlife.iterrpg.procedures.ZapHitProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 HomingZapEntity 撞击方块时把 this.getOwner() 错传给 ZapHitProcedure 导致电击发射者自身的缺陷。
 */
@Mixin(HomingZapEntity.class)
public abstract class HomingZapEntityMixin extends AbstractArrow {

    protected HomingZapEntityMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Redirect(
            method = "onHitBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/ZapHitProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
                    remap = false
            )
    )
    private void iter$preventSelfShockOnHitBlock(LevelAccessor world, Entity owner, Entity proj) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            ZapHitProcedure.execute(world, owner, proj);
            return;
        }
        if (world instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    (SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                    this.getX(),
                    this.getY() + 0.1,
                    this.getZ(),
                    6,
                    0.15,
                    0.15,
                    0.15,
                    0.05
            );
            this.discard();
        }
    }
}
