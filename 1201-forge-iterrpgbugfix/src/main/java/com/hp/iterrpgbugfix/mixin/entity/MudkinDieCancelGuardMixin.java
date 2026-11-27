package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.MudkinEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P1（MCR-20 / MCR-29）：为继承 TamableAnimal 的 MudkinEntity#die 补充死亡取消守卫。
 */
@Mixin(MudkinEntity.class)
public abstract class MudkinDieCancelGuardMixin extends TamableAnimal {
    protected MudkinDieCancelGuardMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(
            method = "die",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/TamableAnimal;die(Lnet/minecraft/world/damagesource/DamageSource;)V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true
    )
    private void iter$guardCancelledMudkinDeath(DamageSource source, CallbackInfo ci) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled() && !this.isDeadOrDying()) {
            ci.cancel();
        }
    }
}
