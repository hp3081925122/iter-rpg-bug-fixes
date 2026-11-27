package com.hp.iterrpgbugfix.mixin.core;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterContainerHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.network.NetworkEvent;
import net.thirdlife.iterrpg.IterRpgMod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 修复 IterRpgMod 延迟任务队列泄漏与异常中断、停服清理及网络消息 ID 注册并发隐患（MCR-01 / MCR-02）。
 */
@Mixin(value = IterRpgMod.class, remap = false)
public abstract class IterRpgModMixin {
    @Shadow
    @Final
    private static Collection<AbstractMap.SimpleEntry<Runnable, Integer>> workQueue;

    @Shadow
    private static int messageID;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void iterrpgbugfix$onConstruct(CallbackInfo ci) {
        IterContainerHelper.registerWorkQueueCleaner(workQueue);
    }

    @Inject(method = "addNetworkMessage", at = @At("HEAD"), cancellable = true)
    private static <T> void iterrpgbugfix$synchronizedAddNetworkMessage(
            Class<T> messageType,
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        synchronized (IterRpgMod.class) {
            IterRpgMod.PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
            messageID++;
        }
        ci.cancel();
    }

    @Inject(method = "queueServerWork", at = @At("HEAD"), cancellable = true)
    private static void iterrpgbugfix$safeQueueServerWork(int tick, Runnable action, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        if (action != null && Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            int clampedTick = tick <= 0 ? 1 : tick;
            workQueue.add(new AbstractMap.SimpleEntry<>(action, clampedTick));
        }
        ci.cancel();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void iterrpgbugfix$safeTick(TickEvent.ServerTickEvent event, CallbackInfo ci) {
        if (!IterBugFixConfig.isCoreAndVariablesEnabled()) {
            return;
        }
        if (event != null && event.phase == TickEvent.Phase.END) {
            IterContainerHelper.tickWorkQueue(workQueue);
        }
        ci.cancel();
    }
}
