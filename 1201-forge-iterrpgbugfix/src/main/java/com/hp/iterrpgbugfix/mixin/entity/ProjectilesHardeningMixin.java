package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.thirdlife.iterrpg.entity.JavelinProjectileEntity;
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
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 全部 29 个 AbstractArrow 投射物加固：
 * 1. 修复 getPickupItem() 与客户端 getItem() 直接返回共享静态 PROJECTILE_ITEM 导致的物品栈污染；
 * 2. 修正 VolatileFireballEntity 错绑发射器武器的问题，改为火焰弹副本；
 * 3. 阻止 doPostHurtEffects 中 entity.setArrowCount(count - 1) 发生负数下溢。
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
        JavelinProjectileEntity.class,
        MagmanumBulletEntity.class,
        RockProjectileEntity.class,
        SeaArrowEntity.class,
        SeedBulletEntity.class,
        SeekingChargeEntity.class,
        VolatileFireballEntity.class,
        WindSpearEntity.class
})
public abstract class ProjectilesHardeningMixin extends AbstractArrow {

    protected ProjectilesHardeningMixin(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Inject(method = "getPickupItem", at = @At("RETURN"), cancellable = true)
    private void iter$copyPickupItem(CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        if ((Object) this instanceof VolatileFireballEntity) {
            cir.setReturnValue(new ItemStack(Items.FIRE_CHARGE));
            return;
        }
        ItemStack stack = cir.getReturnValue();
        if (stack != null && !stack.isEmpty()) {
            cir.setReturnValue(stack.copy());
        }
    }

    @Inject(method = "getItem", at = @At("RETURN"), cancellable = true, require = 0)
    private void iter$copyRenderItem(CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        if ((Object) this instanceof VolatileFireballEntity) {
            cir.setReturnValue(new ItemStack(Items.FIRE_CHARGE));
            return;
        }
        ItemStack stack = cir.getReturnValue();
        if (stack != null && !stack.isEmpty()) {
            cir.setReturnValue(stack.copy());
        }
    }

    @Redirect(
            method = "doPostHurtEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;setArrowCount(I)V"
            )
    )
    private void iter$clampArrowCount(LivingEntity target, int arrowCount) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            target.setArrowCount(Math.max(0, arrowCount));
        } else {
            target.setArrowCount(arrowCount);
        }
    }
}
