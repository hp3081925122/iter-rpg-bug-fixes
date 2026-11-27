package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.JavelinProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * 哥布林钢标枪（唯一未覆写 tick() 的投射物）寿命与插地安全清理：
 * 保留可插地拾取行为，同时在服务端限制最长飞行与插地滞留时长，避免大量标枪长期堆积。
 */
@Mixin(JavelinProjectileEntity.class)
public abstract class JavelinProjectileMixin extends AbstractArrow {

    @Unique
    private int iter$inGroundTicks;

    protected JavelinProjectileMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled() || this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        int maxLifetime = IterBugFixConfig.getProjectileMaxLifetimeTicks();
        if (this.inGround) {
            this.iter$inGroundTicks++;
            int groundLimit = Math.min(600, maxLifetime);
            if (this.iter$inGroundTicks >= groundLimit) {
                this.discard();
            }
        } else {
            this.iter$inGroundTicks = 0;
            if (this.tickCount >= maxLifetime) {
                this.discard();
            }
        }
    }
}
