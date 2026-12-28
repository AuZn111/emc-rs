package com.wintercogs.emcrs.network;

import com.wintercogs.emcrs.EMCRS;
import net.minecraftforge.fml.ModList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class EmcNetworkHandler {
    private static final String PROTOCOL = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(EMCRS.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private EmcNetworkHandler() {
    }

    public static void register() {
        if (ModList.get().isLoaded("refinedstorage")) {
            CHANNEL.registerMessage(0, EmcActionPacket.class,
                    EmcActionPacket::encode,
                    EmcActionPacket::decode,
                    EmcActionPacket::handle);
        }
        CHANNEL.registerMessage(1, GateStatePacket.class,
                GateStatePacket::encode,
                GateStatePacket::decode,
                GateStatePacket::handle);
    }

    public static void sendToServer(EmcActionPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, GateStatePacket packet) {
        if (player.connection != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }
}
