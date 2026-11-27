package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SolsticeReleaseProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复至日剑释放日球：移除 MCR-03 客户端引用、修复 SOLSPHERE 判空 NPE、收归服务端扣耐久与写 NBT。
 */
@Mixin(value = SolsticeReleaseProcedure.class, remap = false)
public abstract class SolsticeReleaseProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled() && !IterBugFixConfig.isDedicatedServerFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleSolsticeRelease(world, x, y, z, entity, itemstack);
        ci.cancel();
    }
}
