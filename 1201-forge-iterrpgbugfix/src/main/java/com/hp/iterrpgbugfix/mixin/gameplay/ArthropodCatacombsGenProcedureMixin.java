package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterGameplayHelper;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.procedures.ArthropodCatacombsGenProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复节肢墓穴生成过程：修正二层南通道坐标笔误、补全 11 号房、以原生方块填充替换 48 条 fill 指令并先自毁触发块。
 */
@Mixin(value = ArthropodCatacombsGenProcedure.class, remap = false)
public abstract class ArthropodCatacombsGenProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$execute(LevelAccessor world, double x, double y, double z, CallbackInfo ci) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        IterGameplayHelper.handleArthropodCatacombsGen(world, x, y, z);
        ci.cancel();
    }
}
