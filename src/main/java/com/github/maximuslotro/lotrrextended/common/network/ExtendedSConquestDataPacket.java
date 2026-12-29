package com.github.maximuslotro.lotrrextended.common.network;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.github.maximuslotro.lotrrextended.common.data.ExtendedConquestDataHolder;
import com.github.maximuslotro.lotrrextended.common.data.ExtendedLevelData;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestPos;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestRegion;

import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class ExtendedSConquestDataPacket {
	private final boolean shouldReset;
	private final Map<ExtendedConquestPos, ExtendedConquestRegion> conquestMap;
	private final int conquestScale;

	private ExtendedSConquestDataPacket(boolean pShouldReset, int pConquestScale, Map<ExtendedConquestPos, ExtendedConquestRegion> pConquestMap) {
		this.shouldReset = pShouldReset;
		this.conquestScale = pConquestScale;
		this.conquestMap = pConquestMap;
	}

	public static ExtendedSConquestDataPacket forData(int pConquestScale, Map<ExtendedConquestPos, ExtendedConquestRegion> pConquestMap) {
		return new ExtendedSConquestDataPacket(false, pConquestScale, pConquestMap);
	}

	public static ExtendedSConquestDataPacket makeResetPacket(int pConquestScale) {
		return new ExtendedSConquestDataPacket(true, pConquestScale, Collections.emptyMap());
	}

	public static ExtendedSConquestDataPacket makeNotPledged() {
		return new ExtendedSConquestDataPacket(true, 0, Collections.emptyMap());
	}

	public static void encode(ExtendedSConquestDataPacket packet, PacketBuffer buf) {
		buf.writeBoolean(packet.shouldReset);
		buf.writeInt(packet.conquestScale);
		buf.writeInt(packet.conquestMap.size());
		for(ExtendedConquestRegion region : packet.conquestMap.values()) {
			region.writeBuf(buf);
		}
	}

	public static ExtendedSConquestDataPacket decode(PacketBuffer buf) {
		boolean shouldReset = buf.readBoolean();
		int conquestScale = buf.readInt();
		int mapSize = buf.readInt();
		Map<ExtendedConquestPos, ExtendedConquestRegion> conquestMap = new HashMap<>(Math.max(0, mapSize));
		for(int i=0; i<mapSize; i++) {
			ExtendedConquestRegion region = ExtendedConquestRegion.readBuf(buf);
			conquestMap.put(region.getConquestPos(), region);
		}
		return new ExtendedSConquestDataPacket(shouldReset, conquestScale, conquestMap);
	}

	public int getConquestScale() {
		return conquestScale;
	}

	public Map<ExtendedConquestPos, ExtendedConquestRegion> getConquestMap() {
		return conquestMap;
	}

	public static void handle(ExtendedSConquestDataPacket packet, Supplier<NetworkEvent.Context> context) {
		context.get().setPacketHandled(true);
		context.get().enqueueWork(() -> {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->  {
				ExtendedConquestDataHolder holder = ExtendedLevelData.clientInstance().getConquestData();
				if(packet.shouldReset) {
					holder.setGridSquareScale(packet.conquestScale);
					holder.clearConquestMap();
					return;
				}else{
					holder.receiveConquestDataOnClient(packet);
				}
			});
		});
	}
}