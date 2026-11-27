package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.PeeperEntity;
import net.thirdlife.iterrpg.entity.StarWormSegmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-14：解除普通洞穴怪 PeeperEntity 与多节星虫躯干 StarWormSegmentEntity 的强制持久化，
 * 避免占满刷怪池及主头消失后躯干永久留存反复触发掉落。
 */
@Mixin({
        PeeperEntity.class,
        StarWormSegmentEntity.class
})
public abstract class EntityPersistenceFixMixin extends Mob {
    protected EntityPersistenceFixMixin(EntityType<? extends Mob> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;)V", at = @At("RETURN"))
    private void iter$clearConstructorPersistence(EntityType<?> entityType, Level level, CallbackInfo ci) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            ((MobPersistenceAccessor) this).iter$setPersistenceRequired(false);
        }
    }

    @Inject(method = "removeWhenFarAway", at = @At("HEAD"), cancellable = true)
    private void iter$allowNaturalDespawn(double distanceToClosestPlayer, CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            cir.setReturnValue(!this.hasCustomName());
        }
    }
}
