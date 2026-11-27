package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.OneperworldDungeonsPlaceProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复单世界巨石阵放置：修正 getHeight X/Z 反传、强制取主世界、改用区块加载懒放置避免首次进服同步加载 12 处 7500 格远端区块冻服。
 */
@Mixin(value = OneperworldDungeonsPlaceProcedure.class, remap = false)
public abstract class OneperworldDungeonsPlaceProcedureMixin {

    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$execute(Event event, LevelAccessor world, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleOneperworldDungeonsPlace(world);
        ci.cancel();
    }
}
