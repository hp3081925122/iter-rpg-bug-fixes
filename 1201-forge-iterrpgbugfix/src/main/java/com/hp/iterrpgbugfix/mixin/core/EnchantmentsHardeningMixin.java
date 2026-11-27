package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.thirdlife.iterrpg.enchantment.AttunementEnchantment;
import net.thirdlife.iterrpg.enchantment.AutomaticEnchantment;
import net.thirdlife.iterrpg.enchantment.BlightedBladeEnchantment;
import net.thirdlife.iterrpg.enchantment.DexterityEnchantment;
import net.thirdlife.iterrpg.enchantment.FirepowerEnchantment;
import net.thirdlife.iterrpg.enchantment.RigourEnchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 6 个自定义附魔铁砧失效与附魔分类错配（Firepower 绝版修复、法杖铁砧生效且不误附普通剑、特种弓与 #forge:tools/bows 兼容、零堆分配）（MCR-36）。
 */
@Mixin({
        FirepowerEnchantment.class,
        AttunementEnchantment.class,
        DexterityEnchantment.class,
        RigourEnchantment.class,
        AutomaticEnchantment.class,
        BlightedBladeEnchantment.class
})
public abstract class EnchantmentsHardeningMixin extends Enchantment {
    protected EnchantmentsHardeningMixin(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] applicableSlots) {
        super(rarity, category, applicableSlots);
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return super.canEnchant(stack);
        }
        return IterContainerHelper.canEnchantCustom(this, stack);
    }

    @Inject(method = "canApplyAtEnchantingTable", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$zeroAllocTableCheck(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.canEnchantCustom(this, stack));
    }
}
