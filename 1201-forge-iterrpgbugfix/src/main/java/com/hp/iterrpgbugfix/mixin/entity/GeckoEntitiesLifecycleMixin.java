package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.AirElementalEntity;
import net.thirdlife.iterrpg.entity.InsatiableEntity;
import net.thirdlife.iterrpg.entity.VoidElementalEntity;
import net.thirdlife.iterrpg.entity.WaterElementalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P1（MCR-20 / MCR-38）：覆盖全部 4 个 GeckoLib 4 实体：
 * 1. 跳过 baseTick() 内无意义的每 tick refreshDimensions() 碰撞箱重建；
 * 2. 修复 tickDeath() 缺失 !isClientSide() 守卫并补发死亡烟雾事件 (byte)60。
 */
@Mixin({
        AirElementalEntity.class,
        InsatiableEntity.class,
        VoidElementalEntity.class,
        WaterElementalEntity.class
})
public abstract class GeckoEntitiesLifecycleMixin extends Monster {
    @Unique
    private boolean iter$inConstantBaseTick;

    @Unique
    private boolean iter$dimCached;

    @Unique
    private Pose iter$lastPose;

    @Unique
    private boolean iter$lastBaby;

    protected GeckoEntitiesLifecycleMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void iter$enterBaseTick(CallbackInfo ci) {
        this.iter$inConstantBaseTick = true;
    }

    @Inject(method = "baseTick", at = @At("RETURN"))
    private void iter$exitBaseTick(CallbackInfo ci) {
        this.iter$inConstantBaseTick = false;
    }

    @Override
    public void refreshDimensions() {
        if (this.iter$inConstantBaseTick && IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            Pose pose = this.getPose();
            boolean baby = this.isBaby();
            if (this.iter$dimCached && this.iter$lastPose == pose && this.iter$lastBaby == baby) {
                return;
            }
            this.iter$dimCached = true;
            this.iter$lastPose = pose;
            this.iter$lastBaby = baby;
        }
        super.refreshDimensions();
    }

    @Inject(method = "tickDeath", at = @At("HEAD"), cancellable = true)
    private void iter$fixGeckoTickDeath(CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        ci.cancel();
        ++this.deathTime;
        if (this.deathTime >= 20 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
            this.dropExperience();
        }
    }
}
