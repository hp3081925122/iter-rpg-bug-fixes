package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import net.thirdlife.iterrpg.procedures.WorldLoadConditionCheckProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复世界加载时客户端覆写服务端配置缓存以及 21 连发全量同步包风暴（MCR-04）。
 */
@Mixin(value = WorldLoadConditionCheckProcedure.class, remap = false)
public abstract class WorldLoadConditionCheckProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void iterrpgbugfix$serverOnlySingleSync(Event event, LevelAccessor world, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        IterContainerHelper.applyWorldLoadConfig(world);
        ci.cancel();
    }
}
