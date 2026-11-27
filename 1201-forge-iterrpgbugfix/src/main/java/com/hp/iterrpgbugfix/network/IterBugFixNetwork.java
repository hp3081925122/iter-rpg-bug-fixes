package com.hp.iterrpgbugfix.network;

import com.hp.iterrpgbugfix.IterRpgBugFixMod;
import com.hp.iterrpgbugfix.client.IterClientPacketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.world.inventory.ElementalControllerGuiMenu;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * 补丁专用轻量网络通道：
 * 1. ElementalControllerSyncPacket（C2S）：替代服务端直接读取客户端 Checkbox 导致的专用服必崩与联机清零问题；
 * 2. RuneActivationEffectPacket（S2C）：将符文诱怪激活图腾特效安全隔离至客户端播放。
 */
public final class IterBugFixNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(IterRpgBugFixMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static boolean registered = false;

    private IterBugFixNetwork() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(
                id++,
                ElementalControllerSyncPacket.class,
                ElementalControllerSyncPacket::encode,
                ElementalControllerSyncPacket::decode,
                ElementalControllerSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                id++,
                RuneActivationEffectPacket.class,
                RuneActivationEffectPacket::encode,
                RuneActivationEffectPacket::decode,
                RuneActivationEffectPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void sendElementalControllerSync(boolean earth, boolean water, boolean air, boolean fire, boolean voidEl) {
        CHANNEL.sendToServer(new ElementalControllerSyncPacket(earth, water, air, fire, voidEl));
    }

    public static void sendRuneActivationEffect(ServerPlayer player, ItemStack stack) {
        if (player != null && player.connection != null && stack != null && !stack.isEmpty()) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new RuneActivationEffectPacket(stack.copy()));
        }
    }

    /**
     * 元素控制器状态同步 C2S 数据包。
     */
    public static final class ElementalControllerSyncPacket {
        private final boolean earth;
        private final boolean water;
        private final boolean air;
        private final boolean fire;
        private final boolean voidEl;

        public ElementalControllerSyncPacket(boolean earth, boolean water, boolean air, boolean fire, boolean voidEl) {
            this.earth = earth;
            this.water = water;
            this.air = air;
            this.fire = fire;
            this.voidEl = voidEl;
        }

        public static void encode(ElementalControllerSyncPacket msg, FriendlyByteBuf buf) {
            buf.writeBoolean(msg.earth);
            buf.writeBoolean(msg.water);
            buf.writeBoolean(msg.air);
            buf.writeBoolean(msg.fire);
            buf.writeBoolean(msg.voidEl);
        }

        public static ElementalControllerSyncPacket decode(FriendlyByteBuf buf) {
            return new ElementalControllerSyncPacket(
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }

        public static void handle(ElementalControllerSyncPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
            NetworkEvent.Context ctx = ctxSup.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                if (!(player.containerMenu instanceof ElementalControllerGuiMenu menu) || !menu.stillValid(player)) {
                    return;
                }
                IterRpgModVariables.MapVariables vars = IterRpgModVariables.MapVariables.get(player.level());
                vars.unlocked_earth = msg.earth;
                vars.unlocked_water = msg.water;
                vars.unlocked_air = msg.air;
                vars.unlocked_fire = msg.fire;
                vars.unlocked_void = msg.voidEl;
                vars.syncData(player.level());
            });
            ctx.setPacketHandled(true);
        }
    }

    /**
     * 元素符文触发图腾动画 S2C 数据包。
     */
    public static final class RuneActivationEffectPacket {
        private final ItemStack stack;

        public RuneActivationEffectPacket(ItemStack stack) {
            this.stack = stack;
        }

        public static void encode(RuneActivationEffectPacket msg, FriendlyByteBuf buf) {
            buf.writeItem(msg.stack);
        }

        public static RuneActivationEffectPacket decode(FriendlyByteBuf buf) {
            return new RuneActivationEffectPacket(buf.readItem());
        }

        public static void handle(RuneActivationEffectPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
            NetworkEvent.Context ctx = ctxSup.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT,
                    () -> () -> IterClientPacketHelper.displayItemActivation(msg.stack)
            ));
            ctx.setPacketHandled(true);
        }
    }
}
