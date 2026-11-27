package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.ArcaneBlastEntity;
import net.thirdlife.iterrpg.entity.ArcaneBoltEntity;
import net.thirdlife.iterrpg.entity.BonbProjectileEntity;
import net.thirdlife.iterrpg.entity.DemonbloodProjectileEntity;
import net.thirdlife.iterrpg.entity.DiamondBulletEntity;
import net.thirdlife.iterrpg.entity.DropletMagicEntity;
import net.thirdlife.iterrpg.entity.DropletProjectileProjectileEntity;
import net.thirdlife.iterrpg.entity.DwarvenBulletEntity;
import net.thirdlife.iterrpg.entity.EchoAftermathEntity;
import net.thirdlife.iterrpg.entity.EchoArrowProjectileEntity;
import net.thirdlife.iterrpg.entity.EmberProjEntity;
import net.thirdlife.iterrpg.entity.EmptyProjectileEntity;
import net.thirdlife.iterrpg.entity.FireballProjectileProjectileEntity;
import net.thirdlife.iterrpg.entity.FlameboltEntity;
import net.thirdlife.iterrpg.entity.FlintBulletEntity;
import net.thirdlife.iterrpg.entity.FrostSpikeEntity;
import net.thirdlife.iterrpg.entity.HellblazeBoltProjectileEntity;
import net.thirdlife.iterrpg.entity.HomingBubbleEntity;
import net.thirdlife.iterrpg.entity.HomingTearEntity;
import net.thirdlife.iterrpg.entity.HomingZapEntity;
import net.thirdlife.iterrpg.entity.IronBulletEntity;
import net.thirdlife.iterrpg.entity.MagmanumBulletEntity;
import net.thirdlife.iterrpg.entity.RockProjectileEntity;
import net.thirdlife.iterrpg.entity.SeaArrowEntity;
import net.thirdlife.iterrpg.entity.SeedBulletEntity;
import net.thirdlife.iterrpg.entity.SeekingChargeEntity;
import net.thirdlife.iterrpg.entity.VolatileFireballEntity;
import net.thirdlife.iterrpg.entity.WindSpearEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 全部 28 个覆写 tick() 的落地即毁投射物寿命与拾取加固：
 * 1. 服务端禁止被意外设为 ALLOWED 的法术/子弹投射物落地刷物品；
 * 2. 强制执行最大存活时长上限（无重力魔弹收紧至 160 tick 以内），防止飞向空域永久滞留。
 */
@Mixin({
        ArcaneBlastEntity.class,
        ArcaneBoltEntity.class,
        BonbProjectileEntity.class,
        DemonbloodProjectileEntity.class,
        DiamondBulletEntity.class,
        DropletMagicEntity.class,
        DropletProjectileProjectileEntity.class,
        DwarvenBulletEntity.class,
        EchoAftermathEntity.class,
        EchoArrowProjectileEntity.class,
        EmberProjEntity.class,
        EmptyProjectileEntity.class,
        FireballProjectileProjectileEntity.class,
        FlameboltEntity.class,
        FlintBulletEntity.class,
        FrostSpikeEntity.class,
        HellblazeBoltProjectileEntity.class,
        HomingBubbleEntity.class,
        HomingTearEntity.class,
        HomingZapEntity.class,
        IronBulletEntity.class,
        MagmanumBulletEntity.class,
        RockProjectileEntity.class,
        SeaArrowEntity.class,
        SeedBulletEntity.class,
        SeekingChargeEntity.class,
        VolatileFireballEntity.class,
        WindSpearEntity.class
})
public abstract class ProjectilesTickLifetimeMixin extends AbstractArrow {

    protected ProjectilesTickLifetimeMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void iter$enforceLifetimeAndPickup(CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled() || this.level().isClientSide()) {
            return;
        }
        if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
            this.pickup = AbstractArrow.Pickup.DISALLOWED;
        }
        int maxLifetime = IterBugFixConfig.getProjectileMaxLifetimeTicks();
        int effectiveLimit = this.isNoGravity() ? Math.min(160, maxLifetime) : maxLifetime;
        if (this.tickCount >= effectiveLimit) {
            this.discard();
            ci.cancel();
        }
    }
}
