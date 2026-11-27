package com.hp.iterrpgbugfix.mixin.gameplay;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.thirdlife.iterrpg.item.ElementalArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复终极元素甲渲染贴图路径（MCR-22）：只读 hasTag 避免每渲染帧向干净盔甲写入空 NBT。
 */
@Mixin(ElementalArmorItem.class)
public abstract class ElementalArmorItemMixin {

    @Inject(method = "getArmorTexture", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type, CallbackInfoReturnable<String> cir) {
        if (!IterBugFixConfig.isCombatStatsAndProceduresEnabled()) {
            return;
        }
        int element = (int) IterBugFixHelper.getTagDouble(stack, "element", 0.0);
        String prefix = switch (element) {
            case 1 -> "ocean";
            case 2 -> "sky";
            case 3 -> "hell";
            case 4 -> "end";
            default -> "forest";
        };
        cir.setReturnValue("iter_rpg:textures/models/armor/" + prefix + (slot != EquipmentSlot.LEGS ? "_armor_layer_1.png" : "_armor_layer_2.png"));
    }
}
