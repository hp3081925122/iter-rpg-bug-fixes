package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.procedures.ReturnAmmo1Procedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

/**
 * 修复 MCR-22：只读检查物品弹药 NBT 并使用 ResourceLocation.tryParse，消除悬停写空 NBT 与非法弹药 ID 崩端。
 */
@Mixin(value = ReturnAmmo1Procedure.class, remap = false)
public abstract class ReturnAmmo1ProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterBugFix$safeReturnAmmoName(ItemStack itemstack, CallbackInfoReturnable<String> cir) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        if (itemstack == null || itemstack.isEmpty() || !itemstack.hasTag()) {
            cir.setReturnValue(ItemStack.EMPTY.getDisplayName().getString());
            return;
        }
        String ammoId = IterBugFixHelper.getTagString(itemstack, "ammo1");
        if (ammoId.isEmpty()) {
            cir.setReturnValue(ItemStack.EMPTY.getDisplayName().getString());
            return;
        }
        ResourceLocation parsed = ResourceLocation.tryParse(ammoId.toLowerCase(Locale.ENGLISH));
        if (parsed == null) {
            cir.setReturnValue(ItemStack.EMPTY.getDisplayName().getString());
            return;
        }
        Item ammoItem = ForgeRegistries.ITEMS.getValue(parsed);
        if (ammoItem == null || ammoItem == Items.AIR) {
            cir.setReturnValue(ItemStack.EMPTY.getDisplayName().getString());
            return;
        }
        cir.setReturnValue(new ItemStack(ammoItem).getDisplayName().getString());
    }
}
