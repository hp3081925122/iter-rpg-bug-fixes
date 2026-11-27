package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.NetherBundleLinkProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复下界包裹绑定下界箱消息在服务端预翻译问题，改为标准 Component.translatable 客户端本地化组件（MCR-43）。
 */
@Mixin(value = NetherBundleLinkProcedure.class, remap = false)
public abstract class NetherBundleLinkProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$localizedNetherBundleLink(
            LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled() && !IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            return;
        }
        IterContainerHelper.executeNetherBundleLink(world, x, y, z, entity, itemstack);
        ci.cancel();
    }
}
