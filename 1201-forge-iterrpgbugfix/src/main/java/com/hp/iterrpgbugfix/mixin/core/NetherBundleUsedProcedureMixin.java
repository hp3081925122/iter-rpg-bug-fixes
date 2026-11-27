package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.NetherBundleUsedProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复下界包裹远程打开下界箱时跨维误触发当前维度同坐标方块 .use() 的漏洞，改为直接安全打开目标维度箱子菜单。
 */
@Mixin(value = NetherBundleUsedProcedure.class, remap = false)
public abstract class NetherBundleUsedProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeRemoteOpenNetherChest(
            LevelAccessor world, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        IterContainerHelper.executeNetherBundleRemoteOpen(world, entity, itemstack);
        ci.cancel();
    }
}
