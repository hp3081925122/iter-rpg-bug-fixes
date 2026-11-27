package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.thirdlife.iterrpg.client.gui.ArcanistTableGuiScreen;
import net.thirdlife.iterrpg.client.gui.CoinPouchGuiScreen;
import net.thirdlife.iterrpg.client.gui.ElementalArmorModeSwitchGuiScreen;
import net.thirdlife.iterrpg.client.gui.GnawerGuiScreen;
import net.thirdlife.iterrpg.client.gui.GrimLockerGuiScreen;
import net.thirdlife.iterrpg.client.gui.MobPlacerGUIScreen;
import net.thirdlife.iterrpg.client.gui.NetherBundleGuiScreen;
import net.thirdlife.iterrpg.client.gui.NetherChestGuiScreen;
import net.thirdlife.iterrpg.client.gui.SkillIdolGuiScreen;
import net.thirdlife.iterrpg.client.gui.SpellbookGuiScreen;
import net.thirdlife.iterrpg.client.gui.TradingScreenScreen;
import net.thirdlife.iterrpg.client.gui.VoidMawGuiScreen;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复 GUI-04：在界面关闭时统一清理其余 12 个 Screen 的静态 Menu.guistate（第 13 个 ElementalControllerGuiScreen 在专属 Mixin 中先发包再清理），消除 ClientLevel 泄漏。
 */
@Mixin({
        ArcanistTableGuiScreen.class,
        CoinPouchGuiScreen.class,
        ElementalArmorModeSwitchGuiScreen.class,
        GnawerGuiScreen.class,
        GrimLockerGuiScreen.class,
        MobPlacerGUIScreen.class,
        NetherBundleGuiScreen.class,
        NetherChestGuiScreen.class,
        SkillIdolGuiScreen.class,
        SpellbookGuiScreen.class,
        TradingScreenScreen.class,
        VoidMawGuiScreen.class
})
public abstract class GuiScreenCleanupMixin extends AbstractContainerScreen<AbstractContainerMenu> {

    protected GuiScreenCleanupMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void removed() {
        super.removed();
        if (IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
            IterClientRenderHelper.clearGuiStateForScreen(this);
        }
    }
}
