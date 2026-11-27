package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.thirdlife.iterrpg.entity.AirElementalEntity;
import net.thirdlife.iterrpg.entity.InsatiableEntity;
import net.thirdlife.iterrpg.entity.VoidElementalEntity;
import net.thirdlife.iterrpg.entity.WaterElementalEntity;
import net.thirdlife.iterrpg.init.EntityAnimationFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 P1（MCR-38）：EntityAnimationFactory 未区分端侧且无 else-if 短路，
 * 服务端在同 tick 立即擦除刚写入的 syncedAnimation 导致 4 个 GeckoLib 实体技能动画频繁丢失。
 * 修复后采用 else-if 短路，客户端立即消费同步动画，服务端延迟 2 tick 复位以便下次重播同名动画。
 */
@Mixin(value = EntityAnimationFactory.class, remap = false)
public abstract class EntityAnimationFactoryMixin {

    @Inject(method = "onEntityTick", at = @At("HEAD"), cancellable = true)
    private static void iter$fixGeckoAnimationSync(LivingEvent.LivingTickEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        ci.cancel();
        if (event == null || event.getEntity() == null) {
            return;
        }
        LivingEntity entity = event.getEntity();
        boolean isClient = entity.level().isClientSide();
        if (entity instanceof VoidElementalEntity syncable) {
            String anim = syncable.getSyncedAnimation();
            if (!"undefined".equals(anim)) {
                if (isClient) {
                    syncable.animationprocedure = anim;
                    syncable.setAnimation("undefined");
                } else if (iter$tickServerResetDelay(syncable)) {
                    syncable.setAnimation("undefined");
                }
            }
        } else if (entity instanceof AirElementalEntity syncable) {
            String anim = syncable.getSyncedAnimation();
            if (!"undefined".equals(anim)) {
                if (isClient) {
                    syncable.animationprocedure = anim;
                    syncable.setAnimation("undefined");
                } else if (iter$tickServerResetDelay(syncable)) {
                    syncable.setAnimation("undefined");
                }
            }
        } else if (entity instanceof WaterElementalEntity syncable) {
            String anim = syncable.getSyncedAnimation();
            if (!"undefined".equals(anim)) {
                if (isClient) {
                    syncable.animationprocedure = anim;
                    syncable.setAnimation("undefined");
                } else if (iter$tickServerResetDelay(syncable)) {
                    syncable.setAnimation("undefined");
                }
            }
        } else if (entity instanceof InsatiableEntity syncable) {
            String anim = syncable.getSyncedAnimation();
            if (!"undefined".equals(anim)) {
                if (isClient) {
                    syncable.animationprocedure = anim;
                    syncable.setAnimation("undefined");
                } else if (iter$tickServerResetDelay(syncable)) {
                    syncable.setAnimation("undefined");
                }
            }
        }
    }

    @Unique
    private static boolean iter$tickServerResetDelay(LivingEntity entity) {
        CompoundTag tag = entity.getPersistentData();
        int delay = tag.getInt("iter_anim_clear_delay");
        if (delay <= 0) {
            tag.putInt("iter_anim_clear_delay", 2);
            return false;
        }
        delay--;
        if (delay <= 0) {
            tag.remove("iter_anim_clear_delay");
            return true;
        }
        tag.putInt("iter_anim_clear_delay", delay);
        return false;
    }
}
