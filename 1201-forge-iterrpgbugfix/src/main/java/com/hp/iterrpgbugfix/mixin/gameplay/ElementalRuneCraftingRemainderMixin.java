package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.item.AirRuneItem;
import net.thirdlife.iterrpg.item.EarthRuneItem;
import net.thirdlife.iterrpg.item.FireRuneItem;
import net.thirdlife.iterrpg.item.VoidRuneItem;
import net.thirdlife.iterrpg.item.WaterRuneItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复全部 5 枚元素符文在 getCraftingRemainingItem 中返回白板 new ItemStack(this)
 * 导致附魔、铁砧自定义命名与 NBT 在参与合成后全部清空的缺陷（MCR-66）。
 * 原符文均无耐久且合成不扣耐久，直接返回保留完整 NBT 的单件副本。
 */
@Mixin({
        AirRuneItem.class,
        EarthRuneItem.class,
        FireRuneItem.class,
        VoidRuneItem.class,
        WaterRuneItem.class
})
public abstract class ElementalRuneCraftingRemainderMixin {

    @Inject(method = "getCraftingRemainingItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$preserveRuneCraftingRemainder(ItemStack itemstack, CallbackInfoReturnable<ItemStack> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterBugFixHelper.preserveCraftingRemainingItem(itemstack, false));
    }
}
