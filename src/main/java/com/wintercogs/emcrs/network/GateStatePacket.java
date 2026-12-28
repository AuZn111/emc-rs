package com.wintercogs.emcrs.network;

import com.wintercogs.emcrs.logic.GateClientState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class GateStatePacket {
    private final boolean unlocked;

    public GateStatePacket(boolean unlocked) {
        this.unlocked = unlocked;
    }

    public boolean isUnlocked() {
        return this.unlocked;
    }

    public static void encode(GateStatePacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.unlocked);
    }

    public static GateStatePacket decode(FriendlyByteBuf buffer) {
        return new GateStatePacket(buffer.readBoolean());
    }

    public static void handle(GateStatePacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> GateClientState.setUnlocked(packet.isUnlocked()));
        context.setPacketHandled(true);
    }
}
