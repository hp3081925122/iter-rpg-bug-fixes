package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.client.IterClientRenderHelper;
import net.minecraft.client.KeyMapping;
import net.thirdlife.iterrpg.init.IterRpgModKeyMappings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 加固全部 4 个客户端按键映射：校验玩家存在、无弹窗且已连接后再向服务端发包，消除无玩家 NPE 与客户端重复执行导致的状态错乱。
 */
@Mixin(value = IterRpgModKeyMappings.class, remap = false)
public abstract class IterRpgModKeyMappingsMixin {

    @Shadow(remap = false)
    @Final
    @Mutable
    public static KeyMapping SET_BONUS_TOGGLE_KEY;

    @Shadow(remap = false)
    @Final
    @Mutable
    public static KeyMapping SPELL_SCROLL_F;

    @Shadow(remap = false)
    @Final
    @Mutable
    public static KeyMapping SPELL_SCROLL_B;

    @Shadow(remap = false)
    @Final
    @Mutable
    public static KeyMapping JUMP_KEYBIND;

    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void iterBugFix$replaceKeyMappingsWithSafeWrappers(CallbackInfo ci) {
        SET_BONUS_TOGGLE_KEY = IterClientRenderHelper.createSafeKeyMapping(
                "key.iter_rpg.set_bonus_toggle_key", 86, "key.categories.gameplay", 0);
        SPELL_SCROLL_F = IterClientRenderHelper.createSafeKeyMapping(
                "key.iter_rpg.spell_scroll_f", 326, "key.categories.gameplay", 1);
        SPELL_SCROLL_B = IterClientRenderHelper.createSafeKeyMapping(
                "key.iter_rpg.spell_scroll_b", 324, "key.categories.gameplay", 2);
        JUMP_KEYBIND = IterClientRenderHelper.createSafeKeyMapping(
                "key.iter_rpg.jump_keybind", 32, "key.categories.movement", 3);
    }
}
