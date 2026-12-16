package com.github.maximuslotro.lotrrextended.common.map.conquest;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.github.maximuslotro.lotrrextended.common.data.ExtendedLevelData;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ExtendedConquestRegion {
	private static final long ONE_HOUR_MS = 60L * 60L * 1000L;
	private static final long DECAY_INTERVAL_MS = 60L * 60L * 1000L; // 1 hour per step

	private ExtendedConquestPos pos;
	private final Map<ResourceLocation, Float> conquestLevels = new ConcurrentHashMap<>();
	private long lastDecayedTime = 0;
	private boolean isDirty = false;

	public ExtendedConquestRegion(int x, int z) {
		this(new ExtendedConquestPos(x, z));
	}

	public ExtendedConquestRegion(ExtendedConquestPos conquestPos) {
		this.pos = Objects.requireNonNull(conquestPos, "Conquest position cannot be null");
		this.lastDecayedTime = System.currentTimeMillis();
	}

	public ExtendedConquestPos getConquestPos() {
		return pos;
	}

	public void setConquestPos(ExtendedConquestPos newPos) {
		if(!this.pos.equals(newPos)) {
			this.pos = newPos;
			markDirty();
		}
	}
	/**
	 * Gets the raw conquest for a faction, not taking into consideration conquest decay
	 * 
	 * </p> Only use for non-essential logic such as displays or messages. Use the {@link ExtendedConquestRegion#getConquest} for gameplay logic
	 * 
	 * </p> Typically used client side
	 * 
	 * @param faction The faction to query for conquest level
	 * @return The conquest level
	 */
	public float getConquestRaw(ResourceLocation faction) {
		return conquestLevels.getOrDefault(faction, 0.0f);
	}
	/**
	 * Gets the conquest for a faction, taking into consideration conquest decay
	 * @param pLevel World needed for client/server checks
	 * @param faction The faction to query for conquest level
	 * @return The conquest level
	 */
	public float getConquest(World pLevel, ResourceLocation faction) {
		applyConquestDecay(pLevel.isClientSide(), System.currentTimeMillis());
		return conquestLevels.getOrDefault(faction, 0.0f);
	}
	/**
	 * Line from wiki: "Conquest decay begins only after there have been no changes in that square for one hour. 
	 * It then decreases by about one point every hour. In order to keep up high rates, you need to keep on fighting enemies in the desired region."
	 * @param isClientside Is this being called clientside
	 * @param currentTime the current system time in milliseconds
	 */
	public synchronized void applyConquestDecay(boolean isClientside, long currentTime) {
		if(isClientside) {
			return;
		}
		if(lastDecayedTime<=0) {
			lastDecayedTime = currentTime;
			return;
		}
		long elapsedDecayTime = currentTime - lastDecayedTime;
		if(elapsedDecayTime<0) {
			// We experienced a time change, update timestamp
			lastDecayedTime = currentTime;
			markDirty();
			return;
		}else if (elapsedDecayTime < ONE_HOUR_MS || conquestLevels.isEmpty()) {
			return;
		}
		long decrementCounts = (elapsedDecayTime - ONE_HOUR_MS) / DECAY_INTERVAL_MS + 1;
		if(decrementCounts<=0) {
			return;
		}
		float decayRate = ExtendedLevelData.getSidedData(isClientside).getConquestData().getGlobalConquestDecayRate(); //TODO see if we should cache this
		float decayAmount = decrementCounts * decayRate;
		boolean changed = false;
		for(Map.Entry<ResourceLocation, Float> entry : conquestLevels.entrySet()) {
			float current = entry.getValue();
			float newTotal = current - decayAmount;
			if(newTotal <= 0) {
				conquestLevels.remove(entry.getKey());
				changed = true;
			}else if(Float.compare(newTotal, current) != 0) {
				entry.setValue(newTotal);
				changed = true;
			}
		}
		lastDecayedTime += decrementCounts * DECAY_INTERVAL_MS;
		if(changed) {
			markDirty();
		}
	}

	public synchronized void setConquestRaw(ResourceLocation faction, float newAmount) {
		if(newAmount <= 0) {
			if(conquestLevels.remove(faction) != null) {
				markDirty();
			}
		}else {
			Float previous = conquestLevels.put(faction, newAmount);
			if(previous == null || Float.compare(previous, newAmount) != 0) {
				markDirty();
			}
		}
	}

	public synchronized void addConquest(World pLevel, ResourceLocation faction, float amount) {
		long now = System.currentTimeMillis();
		float current = getConquest(pLevel, faction);
		float newTotal = current + amount;
		this.lastDecayedTime = now; // Ensure when new conquest is added in the middle of a 1-hour grade period, that the timer is reset
		if(newTotal <= 0) {
			if(conquestLevels.remove(faction) != null) {
				markDirty();
			}
		}else {
			Float previous = conquestLevels.put(faction, newTotal);
			if(previous == null || Float.compare(previous, newTotal) != 0) {
				markDirty();
			}
		}
	}

	public Map<ResourceLocation, Float> getConquestLevels() {
		return Collections.unmodifiableMap(conquestLevels);
	}

	public void markDirty() {
		this.isDirty = true;
	}

	public boolean needsSave() {
		return isDirty;
	}

	public CompoundNBT save() {
		CompoundNBT output = new CompoundNBT();
		output.putInt("x", pos.getPosX());
		output.putInt("z", pos.getPosZ());
		output.putLong("LastDecayedTime", lastDecayedTime);

		CompoundNBT factionsNbt = new CompoundNBT();
		for(Map.Entry<ResourceLocation, Float> entry : conquestLevels.entrySet()) {
			factionsNbt.putFloat(entry.getKey().toString(), entry.getValue());
		}
		output.put("Factions", factionsNbt);

		this.isDirty = false;
		return output;
	}

	public static ExtendedConquestRegion loadFromNBT(CompoundNBT nbt) {
		int x = nbt.getInt("x");
		int z = nbt.getInt("z");
		ExtendedConquestRegion region = new ExtendedConquestRegion(x, z);
		region.lastDecayedTime = nbt.getLong("LastDecayedTime");

		if(nbt.contains("Factions", 10)) {
			CompoundNBT factionsNbt = nbt.getCompound("Factions");
			for(String key : factionsNbt.getAllKeys()) {
				ResourceLocation faction = new ResourceLocation(key);
				float level = factionsNbt.getFloat(key);
				if(level > 0.0f) {
					region.conquestLevels.put(faction, level);
				}
			}
		}
		region.isDirty = false;
		return region;
	}

	public void writeBuf(PacketBuffer buf) {
		pos.writeBuf(buf);

		buf.writeInt(conquestLevels.size());
		for(Map.Entry<ResourceLocation, Float> entry : conquestLevels.entrySet()) {
			buf.writeResourceLocation(entry.getKey());
			buf.writeFloat(entry.getValue());
		}
	}

	public static ExtendedConquestRegion readBuf(PacketBuffer buf) {
		ExtendedConquestRegion region = new ExtendedConquestRegion(ExtendedConquestPos.readBuf(buf));

		int conquestSize = buf.readInt();
		for(int i=0; i<conquestSize; i++) {
			ResourceLocation faction = buf.readResourceLocation();
			float level = buf.readFloat();
			region.conquestLevels.put(faction, level);
		}
		return region;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ExtendedConquestRegion that = (ExtendedConquestRegion) o;
		return Objects.equals(this.pos, that.pos);
	}

	@Override
	public int hashCode() {
		return pos.hashCode();
	}

	@Override
	public String toString() {
		return "ExtendedConquestRegion{" + "pos=" + pos + '}';
	}
}
