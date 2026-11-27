package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.MobPlacerModelProviderProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-50 & MCR-22：按 (Level, select) 缓存 MobPlacer 预览生物，消灭每帧新建 16 种完整生物并防止污染 ItemStack.EMPTY。
 */
@Mixin(value = MobPlacerModelProviderProcedure.class, remap = false)
public abstract class MobPlacerModelProviderProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterBugFix$returnCachedPreviewEntity(
            LevelAccessor world,
            Entity entity,
            CallbackInfoReturnable<Entity> cir) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterClientRenderHelper.getCachedMobPlacerPreview(world, entity));
    }
}
