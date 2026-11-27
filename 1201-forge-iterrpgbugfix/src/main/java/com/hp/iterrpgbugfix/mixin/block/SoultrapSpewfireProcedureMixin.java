package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.SoultrapSpewfireProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MCR-10 与 MCR-32：灵魂喷火陷阱冷却期短路跳过实体扫描并移除 sendBlockUpdated(3)，
 * 将 5 次玩家扫描合并为单个 Player.class AABB，喷火阶段精准过滤 LivingEntity.class。
 */
@Mixin(value = SoultrapSpewfireProcedure.class, remap = false)
public abstract class SoultrapSpewfireProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        IterBlockHelper.handleSoultrapSpewfire(world, x, y, z);
    }
}
