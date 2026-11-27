package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.DamageTestEntity;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 过滤 DamageTestEntity 与 DwarfEntity 的副手 mobInteract，避免单次右键主副手重复触发交互过程。
 */
@Mixin({DamageTestEntity.class, DwarfEntity.class})
public abstract class EntityMobInteractMainHandMixin extends Monster {

    protected EntityMobInteractMainHandMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void iter$skipOffhandInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
