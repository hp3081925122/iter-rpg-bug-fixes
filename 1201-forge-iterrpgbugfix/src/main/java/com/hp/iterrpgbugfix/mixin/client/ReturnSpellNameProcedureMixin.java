package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.procedures.ReturnSpellNameProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-22 & MCR-39（P0）：彻底根除未装备卷轴时每帧向全局 ItemStack.EMPTY 写入空 NBT 的缺陷，同时缓存 TagKey 与零堆分配读取变量。
 */
@Mixin(value = ReturnSpellNameProcedure.class, remap = false)
public abstract class ReturnSpellNameProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterBugFix$safeReturnSpellName(Entity entity, CallbackInfoReturnable<String> cir) {
        if (!IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            return;
        }
        if (entity == null) {
            cir.setReturnValue("");
            return;
        }

        ItemStack spell = IterBugFixHelper.getPlayerVarsOrDefault(entity).SpellItem;
        if (spell == null) {
            spell = ItemStack.EMPTY;
        }

        String baseName;
        if (!spell.isEmpty() && spell.is(IterClientRenderHelper.SPELL_SCROLLS_TAG)) {
            baseName = IterClientRenderHelper.resolveSpellScrollName(spell);
        } else {
            ItemStack mainHand = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
            if (!mainHand.isEmpty() && mainHand.is(IterClientRenderHelper.SPECIAL_SPELLCASTS_TAG)) {
                ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(mainHand.getItem());
                baseName = itemKey != null
                        ? Component.translatable(itemKey + ".specialspell").getString()
                        : Component.translatable("iterpg.spell.empty").getString();
            } else {
                baseName = Component.translatable("iterpg.spell.empty").getString();
            }
        }

        StringBuilder result = new StringBuilder(baseName);
        if (!spell.isEmpty() && spell.hasTag()) {
            int level = Math.max(0, Math.min(32, (int) IterBugFixHelper.getTagDouble(spell, "level", 0.0)));
            for (int i = 0; i < level; i++) {
                result.append('*');
            }
        }

        if (!spell.isEmpty() && entity instanceof Player player && player.getCooldowns().isOnCooldown(spell.getItem())) {
            int remainPercent = Math.round(player.getCooldowns().getCooldownPercent(spell.getItem(), 0.0F) * 100.0F);
            result.append(" [").append(remainPercent).append(']');
        }

        cir.setReturnValue(result.toString());
    }
}
