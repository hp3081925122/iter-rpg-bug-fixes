package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.LevelAccessor;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.procedures.ControllerInitiateProcedure;
import net.thirdlife.iterrpg.world.inventory.ElementalControllerGuiMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;

/**
 * 修复 ElementalControllerGuiMenu：
 * 1. 关闭菜单时取消双端调用含客户端 Checkbox 引用的 ControllerInitiateProcedure（改为客户端网络包提交）；
 * 2. 加固 stillValid，校验方块存在与交互距离（MCR-03 / MCR-13）。
 */
@Mixin(ElementalControllerGuiMenu.class)
public abstract class ElementalControllerGuiMenuMixin extends AbstractContainerMenu {
    protected ElementalControllerGuiMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Shadow(remap = false)
    private ContainerLevelAccess access;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$validateBlock(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            return;
        }
        cir.setReturnValue(AbstractContainerMenu.stillValid(this.access, player, IterRpgModBlocks.ELEMENTAL_CONTROLLER.get()));
    }

    @Redirect(
            method = "removed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/thirdlife/iterrpg/procedures/ControllerInitiateProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Ljava/util/HashMap;)V",
                    remap = false
            )
    )
    private void iterrpgbugfix$skipUnsafeControllerInitiate(LevelAccessor world, HashMap<?, ?> guistate) {
        if (!IterBugFixConfig.isDedicatedServerFixesEnabled() && !IterBugFixConfig.isContainerAndPacketFixesEnabled()) {
            ControllerInitiateProcedure.execute(world, guistate);
        }
    }
}
