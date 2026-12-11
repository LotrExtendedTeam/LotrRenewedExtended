package com.github.maximuslotro.lotrrextended.common.network;

import java.util.function.Supplier;

import com.github.maximuslotro.lotrrextended.common.inventory.container.ExtendedCoinExchangeContainer;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent.Context;

/**
 * Tells the server that the coin exchange button was pressed and which option it was
 */
public class ExtendedCExchangeCoinsPacket {
	private boolean convertDown;

	public ExtendedCExchangeCoinsPacket(boolean convertDown) {
		this.convertDown = convertDown;
	}

	public static void encode(ExtendedCExchangeCoinsPacket packet, PacketBuffer buf) {
		buf.writeBoolean(packet.convertDown);
	}

	public static ExtendedCExchangeCoinsPacket decode(PacketBuffer buf) {
		return new ExtendedCExchangeCoinsPacket(buf.readBoolean());
	}

	public static void handle(ExtendedCExchangeCoinsPacket packet, Supplier<Context> context) {
		ServerPlayerEntity player = context.get().getSender();
	    if (player.containerMenu instanceof ExtendedCoinExchangeContainer) {
			ExtendedCoinExchangeContainer container = (ExtendedCoinExchangeContainer) player.containerMenu;
			container.handleExchange(packet.convertDown);
		}
		context.get().setPacketHandled(true);
	}
}
