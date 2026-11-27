package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.item.CoinPouchItem;
import net.thirdlife.iterrpg.item.MobPlacerItem;
import net.thirdlife.iterrpg.item.NetherBundleItem;
import net.thirdlife.iterrpg.item.SpellBookItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * 统一加固 4 个便携容器物品（MCR-06 / MCR-22 / MCR-43）：
 * 1. readShareTag 校验 CompoundTag 类型的 Inventory 键，防止铁砧重命名/附魔崩端；
 * 2. getShareTag 拷贝原 Tag 后再写入 Inventory，不原地污染物品栈；
 * 3. use 使用本地化容器标题并为 MobPlacer 补充 OP 与创造模式权限校验。
 */
@Mixin({CoinPouchItem.class, MobPlacerItem.class, NetherBundleItem.class, SpellBookItem.class})
public abstract class PortableBagItemsHardeningMixin extends Item {
    protected PortableBagItemsHardeningMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$safePortableUse(
            Level world, Player entity, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled() && !IterBugFixConfig.isHardcodedLocalizationEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.openPortableBagScreen(this, world, entity, hand));
    }

    @Inject(method = "getShareTag", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$copyOnGetShareTag(ItemStack stack, CallbackInfoReturnable<CompoundTag> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(IterContainerHelper.safeGetShareTag(stack));
    }

    @Inject(method = "readShareTag", at = @At("HEAD"), cancellable = true, remap = false)
    private void iterrpgbugfix$safeReadShareTag(ItemStack stack, @Nullable CompoundTag nbt, CallbackInfo ci) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        super.readShareTag(stack, nbt);
        IterContainerHelper.safeReadShareTag(stack, nbt);
        ci.cancel();
    }
}
