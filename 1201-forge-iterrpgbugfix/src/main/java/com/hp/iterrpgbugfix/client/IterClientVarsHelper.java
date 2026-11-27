package com.hp.iterrpgbugfix.client;

import com.hp.iterrpgbugfix.IterRpgBugFixMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.thirdlife.iterrpg.client.renderer.BlessedAppleRenderer;
import net.thirdlife.iterrpg.client.renderer.FesteringWingsRenderer;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

import java.lang.reflect.Field;

/**
 * 客户端专属辅助类：仅在 Dist.CLIENT 下经由 DistExecutor 调用，
 * 确保物理专用服务端永不加载任何客户端类（MCR-03 / MCR-04）。
 */
public final class IterClientVarsHelper {
    private static Field mainHandHeightField;
    private static Field oMainHandHeightField;
    private static Field offHandHeightField;
    private static Field oOffHandHeightField;
    private static boolean handFieldsResolved = false;

    private IterClientVarsHelper() {
    }

    /**
     * 在客户端主线程安全注册 Curios 渲染器。
     */
    public static void registerCuriosRenderers() {
        CuriosRendererRegistry.register(IterRpgModItems.FESTERING_WINGS.get(), FesteringWingsRenderer::new);
        CuriosRendererRegistry.register(IterRpgModItems.BLESSED_APPLE.get(), BlessedAppleRenderer::new);
    }

    /**
     * 安全重置第一人称手持物品挥动高度，替代原版裸引客户端与私域直访风险。
     */
    public static void disableItemUseAnim(String hand) {
        if (hand == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gameRenderer == null || mc.gameRenderer.itemInHandRenderer == null) {
            return;
        }
        resolveHandFields();
        ItemInHandRenderer renderer = mc.gameRenderer.itemInHandRenderer;
        try {
            if ("right".equals(hand)) {
                if (mainHandHeightField != null) {
                    mainHandHeightField.setFloat(renderer, 1.0F);
                }
                if (oMainHandHeightField != null) {
                    oMainHandHeightField.setFloat(renderer, 1.0F);
                }
            } else if ("left".equals(hand)) {
                if (offHandHeightField != null) {
                    offHandHeightField.setFloat(renderer, 1.0F);
                }
                if (oOffHandHeightField != null) {
                    oOffHandHeightField.setFloat(renderer, 1.0F);
                }
            }
        } catch (Throwable t) {
            IterRpgBugFixMod.LOGGER.debug("Failed to reset ItemInHandRenderer hand height", t);
        }
    }

    private static void resolveHandFields() {
        if (handFieldsResolved) {
            return;
        }
        handFieldsResolved = true;
        try {
            mainHandHeightField = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, "f_109302_");
            oMainHandHeightField = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, "f_109303_");
            offHandHeightField = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, "f_109304_");
            oOffHandHeightField = ObfuscationReflectionHelper.findField(ItemInHandRenderer.class, "f_109305_");
        } catch (Throwable t) {
            IterRpgBugFixMod.LOGGER.debug("Failed to resolve ItemInHandRenderer height fields", t);
        }
    }

    /**
     * 在客户端安全接收 PlayerVariables 同步包，先判空本地玩家防止进服竞态 NPE（MCR-04）。
     */
    public static void applyPlayerVariablesSync(IterRpgModVariables.PlayerVariables data) {
        if (data == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) {
            return;
        }
        mc.player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(variables -> {
            variables.MageStatus = data.MageStatus;
            variables.ItemManaCapacity = data.ItemManaCapacity;
            variables.MagicCooldown = data.MagicCooldown;
            variables.ManabarStyle = data.ManabarStyle;
            variables.ElementalArmorCooldown = data.ElementalArmorCooldown;
            variables.MeleeAttackCooldown = data.MeleeAttackCooldown;
            variables.SetBonusToggle = data.SetBonusToggle;
            variables.ElementalArmorPassiveCooldown = data.ElementalArmorPassiveCooldown;
            variables.SelectedSpell = data.SelectedSpell;
            variables.SpellItem = data.SpellItem;
            variables.SpellbookSlot = data.SpellbookSlot;
            variables.AetherExhaustion = data.AetherExhaustion;
            variables.AetherExhaustionThreshold = data.AetherExhaustionThreshold;
            variables.AetherExhaustionDissipation = data.AetherExhaustionDissipation;
            variables.LastDamageDealt = data.LastDamageDealt;
            variables.LastDamageRecieved = data.LastDamageRecieved;
            variables.Mana = data.Mana;
            variables.MaxMana = data.MaxMana;
            variables.tradepage = data.tradepage;
            variables.earth_lure = data.earth_lure;
            variables.water_lure = data.water_lure;
            variables.air_lure = data.air_lure;
            variables.fire_lure = data.fire_lure;
            variables.void_lure = data.void_lure;
            variables.DropLuck = data.DropLuck;
            variables.ManaOverlay = data.ManaOverlay;
            variables.PlayerCoinAmount = data.PlayerCoinAmount;
            variables.demon_friendly = data.demon_friendly;
            variables.spellbook = data.spellbook;
            variables.spellbookslot = data.spellbookslot;
            variables.CurrentlyTrading = data.CurrentlyTrading;
            variables.price1 = data.price1;
            variables.price2 = data.price2;
            variables.price3 = data.price3;
            variables.price4 = data.price4;
            variables.price5 = data.price5;
            variables.flaps_left = data.flaps_left;
            variables.RegenTick = data.RegenTick;
            variables.EtherBurnout = data.EtherBurnout;
            variables.EtherBurnoutThreshold = data.EtherBurnoutThreshold;
            variables.SpellDrop = data.SpellDrop;
            variables.wandpowerstore = data.wandpowerstore;
            variables.etherstore = data.etherstore;
            variables.ElementalArmorAttackPassive = data.ElementalArmorAttackPassive;
            variables.ElementalArmorAttackPassiveCooldown = data.ElementalArmorAttackPassiveCooldown;
            variables.statselected = data.statselected;
            variables.multiplier_str = data.multiplier_str;
            variables.multiplier_dex = data.multiplier_dex;
            variables.multiplier_wis = data.multiplier_wis;
            variables.multiplier_vit = data.multiplier_vit;
            variables.experience_str = data.experience_str;
            variables.experience_dex = data.experience_dex;
            variables.experience_wis = data.experience_wis;
            variables.experience_vit = data.experience_vit;
            variables.levelsave_str = data.levelsave_str;
            variables.levelsave_dex = data.levelsave_dex;
            variables.levelsave_wis = data.levelsave_wis;
            variables.levelsave_vit = data.levelsave_vit;
        });
    }
}
