package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 加固 PlayerVariables：过滤假玩家与空连接发包，并为 readNBT 补充 CompoundTag 类型校验（MCR-04）。
 */
@Mixin(value = IterRpgModVariables.PlayerVariables.class, remap = false)
public abstract class IterRpgModVariablesPlayerMixin {
    @Inject(method = "syncPlayerVariables", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$guardSyncPlayerVariables(Entity entity, CallbackInfo ci) {
        if (IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixHelper.isRealServerPlayer(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "readNBT", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$guardReadNbt(Tag tag, CallbackInfo ci) {
        if (IterBugFixConfig.isCoreAndVariablesEnabled() && !(tag instanceof CompoundTag)) {
            ci.cancel();
        }
    }
}
