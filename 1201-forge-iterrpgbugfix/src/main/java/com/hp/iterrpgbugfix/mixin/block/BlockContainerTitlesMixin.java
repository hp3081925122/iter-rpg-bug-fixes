package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBlockHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-43：将 7 个交互方块 use() 内部匿名 MenuProvider 中硬编码的英文标题
 * 全部替换为可本地化的标准方块翻译键 block.iter_rpg.<id>。
 */
@Mixin(targets = {
        "net.thirdlife.iterrpg.block.ArcanistTableBlock$1",
        "net.thirdlife.iterrpg.block.ElementalControllerBlock$1",
        "net.thirdlife.iterrpg.block.GnawerBlock$1",
        "net.thirdlife.iterrpg.block.GrimLockerBlock$2",
        "net.thirdlife.iterrpg.block.NetherChestBlock$1",
        "net.thirdlife.iterrpg.block.OfferingAltarBlock$1",
        "net.thirdlife.iterrpg.block.VoidMawBlock$1"
})
public abstract class BlockContainerTitlesMixin {

    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$localizeMenuTitle(CallbackInfoReturnable<Component> cir) {
        if (!IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            return;
        }
        Component localized = IterBlockHelper.getBlockContainerTitle(this.getClass().getName());
        if (localized != null) {
            cir.setReturnValue(localized);
        }
    }
}
