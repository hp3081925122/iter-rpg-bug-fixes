package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterEntityAiHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.entity.GoblinEntity;
import net.thirdlife.iterrpg.entity.GoblinWarriorEntity;
import net.thirdlife.iterrpg.entity.HobgoblinEntity;
import net.thirdlife.iterrpg.procedures.HurtTimerDownProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 P1（MCR-21）：Goblin/GoblinWarrior/Hobgoblin 在 super.hurt() 之前调用 HurtTimerDownProcedure，
 * 导致无敌帧、客户端预测或事件取消时反复叠加 war 仇恨。修复为仅在服务端 super.hurt() 返回 true 后触发。
 */
@Mixin({
        GoblinEntity.class,
        GoblinWarriorEntity.class,
        HobgoblinEntity.class
})
public abstract class GoblinHurtOrderMixin extends Monster {
    protected GoblinHurtOrderMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Redirect(
            method = "hurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/HurtTimerDownProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
                    remap = false
            )
    )
    private void iter$suppressEarlyHurtTimer(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            HurtTimerDownProcedure.execute(world, x, y, z, entity);
        }
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void iter$runHurtTimerAfterDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()
                && Boolean.TRUE.equals(cir.getReturnValue())
                && !this.level().isClientSide()) {
            IterEntityAiHelper.runGoblinHurtAggro(this.level(), this.getX(), this.getY(), this.getZ(), this);
        }
    }
}
