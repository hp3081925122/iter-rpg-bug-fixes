package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.DwarfGalleryCommandProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复矮人画廊命令中 entitytospawn.lookAt 写在判空块外部引发的 NPE 崩服。
 */
@Mixin(value = DwarfGalleryCommandProcedure.class, remap = false)
public abstract class DwarfGalleryCommandProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeDwarfGallery(
            LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled() && !IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return;
        }
        IterContainerHelper.executeDwarfGallery(world, x, y, z);
        ci.cancel();
    }
}
