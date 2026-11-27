package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ArmorSwitchEarthProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复大地元素护甲切换：校验菜单与冷却、延迟回调复检槽位杜绝污染 ItemStack.EMPTY、整型写入 CustomModelData。
 */
@Mixin(value = ArmorSwitchEarthProcedure.class, remap = false)
public abstract class ArmorSwitchEarthProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeSwitchEarth(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeArmorSwitch(world, entity, 0);
        ci.cancel();
    }
}
