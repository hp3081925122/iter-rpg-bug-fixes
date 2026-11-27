package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.ChaosApparitionEntity;
import net.thirdlife.iterrpg.entity.FireElementalEntity;
import net.thirdlife.iterrpg.entity.GiantSpiderEntity;
import net.thirdlife.iterrpg.entity.GrieverEntity;
import net.thirdlife.iterrpg.entity.MournstoneEntity;
import net.thirdlife.iterrpg.entity.PeeperEntity;
import net.thirdlife.iterrpg.entity.SorrowsealedEntity;
import net.thirdlife.iterrpg.entity.WeeperEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P1（MCR-20 / MCR-29）：覆盖 8 个继承 Monster 且覆写 die() 的实体，
 * 在 super.die() 返回后检查 !this.isDeadOrDying()，防止死亡被不死图腾或事件取消后仍触发爆炸/刷怪/颁进度。
 */
@Mixin({
        ChaosApparitionEntity.class,
        FireElementalEntity.class,
        GiantSpiderEntity.class,
        GrieverEntity.class,
        MournstoneEntity.class,
        PeeperEntity.class,
        SorrowsealedEntity.class,
        WeeperEntity.class
})
public abstract class EntityDieCancelGuardMixin extends Monster {
    protected EntityDieCancelGuardMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(
            method = "die",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/Monster;die(Lnet/minecraft/world/damagesource/DamageSource;)V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void iter$guardCancelledDeath(DamageSource source, CallbackInfo ci) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled() && !this.isDeadOrDying()) {
            ci.cancel();
        }
    }
}
