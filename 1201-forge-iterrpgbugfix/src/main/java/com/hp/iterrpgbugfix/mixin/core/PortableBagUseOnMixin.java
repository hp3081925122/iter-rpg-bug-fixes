package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.thirdlife.iterrpg.item.MobPlacerItem;
import net.thirdlife.iterrpg.item.NetherBundleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 NetherBundleItem#useOn 对非下界箱方块误返回 SUCCESS 拦截右键开袋，以及 MobPlacerItem#useOn 缺少 OP 校验。
 */
@Mixin({NetherBundleItem.class, MobPlacerItem.class})
public abstract class PortableBagUseOnMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$safePortableUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        InteractionResult result = IterContainerHelper.handlePortableUseOn((Item) (Object) this, context);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
