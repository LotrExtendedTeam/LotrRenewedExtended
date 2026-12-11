package com.github.maximuslotro.lotrrextended.common.network;

import java.util.function.Supplier;

import com.github.maximuslotro.lotrrextended.common.data.ExtendedLevelData;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

public class ExtendedCRequestConquestDataPacket {

	public ExtendedCRequestConquestDataPacket() {}

	public static void encode(ExtendedCRequestConquestDataPacket packet, PacketBuffer buf) {}

	public static ExtendedCRequestConquestDataPacket decode(PacketBuffer buf) {
		return new ExtendedCRequestConquestDataPacket();
	}

	public static void handle(ExtendedCRequestConquestDataPacket packet, Supplier<NetworkEvent.Context> context) {
		context.get().setPacketHandled(true);
		context.get().enqueueWork(() -> {
			ExtendedLevelData.serverInstance().getConquestData().sendConquestDataToClient(context.get().getSender());
        });
	}

}
