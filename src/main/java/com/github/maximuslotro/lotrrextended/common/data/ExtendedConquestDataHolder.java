package com.github.maximuslotro.lotrrextended.common.data;

import java.io.File;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nonnull;

import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.github.maximuslotro.lotrrextended.common.config.ExtendedServerConfig;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestPos;
import com.github.maximuslotro.lotrrextended.common.map.conquest.ExtendedConquestRegion;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedPacketHandler;
import com.github.maximuslotro.lotrrextended.common.network.ExtendedSConquestDataPacket;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedIOUtils;
import com.github.maximuslotro.lotrrextended.common.world.biome.ExtendedBiomeInformationManager;

import lotr.common.data.LOTRLevelData;
import lotr.common.data.LOTRPlayerData;
import lotr.common.fac.Faction;
import lotr.common.world.map.MapSettingsManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3i;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

// TODO add missing logic
public class ExtendedConquestDataHolder extends ExtendedAbstractLevelDataHolder {
	private final Map<ExtendedConquestPos, ExtendedConquestRegion> conquestMap = new ConcurrentHashMap<>();
	private File conquestFilesFolder;
	private File conquestDataFile;
	private int gridSquareScale=3;
	private int gridRadialSpread=3;
	private int mapScale;
	private int mapOriginX;
	private int mapOriginZ;
	private float globalConquestIncreaseRate=1.0F;
	private float globalConquestDecayRate=1.0F;
	private boolean lazyLoadedData = false;
	// Only present on client
	private boolean isPledged = false;

	public ExtendedConquestDataHolder(ExtendedLevelData pHolder) {
		super(pHolder);
	}

	@Override
	public void tick(ServerWorld level) {
		// TODO determine if by-access or on tick is best way to handle conquest decay
	}

	//######################### Coordinate transformations
	public int getBlocksPerMapPixel() {
		return 1 << mapScale;
	}
	public int getMapPixelsPerConquestRegion() {
		return 1 << gridSquareScale;
	}
	public int getBlocksPerConquestRegion() {
		return 1 << (mapScale + gridSquareScale);
	}
	public int convertWorldToMapPixelX(int xBlock) {
		return Math.floorDiv(xBlock, getBlocksPerMapPixel()) + mapOriginX;
	}
	public int convertWorldToMapPixelZ(int zBlock) {
		return Math.floorDiv(zBlock, getBlocksPerMapPixel()) + mapOriginZ;
	}
	public int convertMapPixelToWorldX(int mapPixelX) {
		return (mapPixelX - mapOriginX) * getBlocksPerMapPixel();
	}
	public int convertMapPixelToWorldZ(int mapPixelZ) {
		return (mapPixelZ - mapOriginZ) * getBlocksPerMapPixel();
	}
	public int convertMapPixelToConquestX(int mapPixelX) {
		return Math.floorDiv(mapPixelX, getMapPixelsPerConquestRegion());
	}
	public int convertMapPixelToConquestZ(int mapPixelZ) {
		return Math.floorDiv(mapPixelZ, getMapPixelsPerConquestRegion());
	}
	public int convertConquestToMapPixelX(int conquestX) {
		return conquestX * getMapPixelsPerConquestRegion();
	}
	public int convertConquestToMapPixelZ(int conquestZ) {
		return conquestZ * getMapPixelsPerConquestRegion();
	}
	public int convertCordsToConquestX(int xBlock) {
		int mapPixelX = convertWorldToMapPixelX(xBlock);
		return convertMapPixelToConquestX(mapPixelX);
	}
	public int convertCordsToConquestZ(int zBlock) {
		int mapPixelZ = convertWorldToMapPixelZ(zBlock);
		return convertMapPixelToConquestZ(mapPixelZ);
	}
	public int getConquestSizeInMapPixels() {
		return getMapPixelsPerConquestRegion();
	}
	public ExtendedConquestPos convertCordsToConquest(int xCord, int zCord) {
		return new ExtendedConquestPos(convertCordsToConquestX(xCord), convertCordsToConquestZ(zCord));
	}
	public ExtendedConquestPos convertVectorToConquest(Vector3d position) {
		return convertCordsToConquest((int)position.x(), (int)position.z());
	}
	public ExtendedConquestPos convertVectorToConquest(Vector3i position) {
		return convertCordsToConquest(position.getX(), position.getZ());
	}
	//######################### Conquest handling
	public void addConquest(PlayerEntity player, float conquestAdd, Faction playerFaction, Faction opposingFaction, BlockPos position, boolean hiredUnit) {
		if(!ExtendedServerConfig.enableConquest.get()) {
			return;
		}
		conquestAdd *= globalConquestIncreaseRate;
		conquestAdd *= ExtendedBiomeInformationManager.INSTANCE.get(player.level.getBiome(position)).getConquestRate();
		if(hiredUnit) {
			conquestAdd *= 0.25F;
		}

		ExtendedConquestPos centerCoord = convertCordsToConquest(position.getX(), position.getZ());
		int radius = gridRadialSpread;
		float decayRate = 0.25F;
		float centerConquestAdded = 0f;
		int cornerCutoff = (2 * radius) - 1;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (Math.abs(dx) + Math.abs(dz) >= cornerCutoff) {
		            continue;
		        }
				double distanceSquared = (dx * dx) + (dz * dz);
				/*
				if (distanceSquared > (radius * radius)) {
					continue;
				}*/
				float distance = (float) Math.sqrt(distanceSquared);
				float spreadMultiplier = Math.max(0.0f, 1.0f - (distance * decayRate));
				float finalConquestForSquare = conquestAdd * spreadMultiplier;
				if (finalConquestForSquare <= 0f) {
					continue;
				}
				ExtendedConquestRegion conquestRegion = getConquestSquare(new ExtendedConquestPos(centerCoord.getPosX() + dx, centerCoord.getPosZ() + dz));
				conquestRegion.addConquest(player.level, playerFaction.getName(), finalConquestForSquare);
				conquestRegion.addConquest(player.level, opposingFaction.getName(), -finalConquestForSquare);
				if (dx == 0 && dz == 0) {
					centerConquestAdded = finalConquestForSquare;
				}
			}
		}

		player.sendMessage(new StringTextComponent(String.format("+%.2f Conquest", centerConquestAdded)), Util.NIL_UUID);
	}
	//########### Conquest map
	public @Nonnull ExtendedConquestRegion getConquestSquare(Vector3i position) {
		return getConquestSquare(convertVectorToConquest(position));
	}
	public @Nonnull ExtendedConquestRegion getConquestSquare(Vector3d position) {
		return getConquestSquare(convertVectorToConquest(position));
	}
	public @Nonnull ExtendedConquestRegion getConquestSquare(@Nonnull ExtendedConquestPos conquestPos) {
		lazyLoadConquestData();
		return conquestMap.computeIfAbsent(conquestPos, id -> loadConquestSquare(id));
	}

	public @Nonnull Map<ExtendedConquestPos, ExtendedConquestRegion> getConquestMap() {
		lazyLoadConquestData();
		return Collections.unmodifiableMap(conquestMap);
	}
	public boolean isConquestMapEmpty() {
		return conquestMap.isEmpty();
	}

	public void clearConquestMap() {
		conquestMap.clear();
		lazyLoadedData=true;
		if(this.holder.getSide().isServer()) {
			if(this.conquestFilesFolder != null && this.conquestFilesFolder.exists()) {
				ExtendedIOUtils.tryDeleteDirectoryContents(this.conquestFilesFolder.toPath());
			}
			ExtendedPacketHandler.sendToAllClients(ExtendedSConquestDataPacket.makeResetPacket(gridSquareScale));
		}
	}
	//########### Conquest scale
	public int getGridSquareScale() {
		return gridSquareScale;
	}
	/**
	 * If called on server, ensure the conquest map was also wiped afterwards
	 * @param gridSquareScale The new grid square scale, represented in powers of 2
	 * */
	public void setGridSquareScale(int gridSquareScale) {
		if(this.gridSquareScale != gridSquareScale) {
			this.gridSquareScale = gridSquareScale;
			this.conquestMap.clear();
			this.lazyLoadedData = false;
			if (this.holder.getSide().isServer()) {
				saveDataFile();
			}
		}
	}

	//########### Conquest rate
	public float getGlobalConquestRate() {
		return globalConquestIncreaseRate;
	}

	public void setGlobalConquestRate(float globalConquestRate) {
		this.globalConquestIncreaseRate = globalConquestRate;
		if(this.holder.getSide().isServer()) {
			saveDataFile();
		}
	}

	public float getGlobalConquestDecayRate() {
		return globalConquestDecayRate;
	}

	public void setGlobalConquestDecayRate(float globalConquestDecayRate) {
		this.globalConquestDecayRate = globalConquestDecayRate;
		if(this.holder.getSide().isServer()) {
			saveDataFile();
		}
	}

	//######################### Data Read/Write + Send/Receive sync
	private ExtendedConquestRegion loadConquestSquare(ExtendedConquestPos conquestPos) {
		CompoundNBT nbt = ExtendedIOUtils.load(getConquestDatafile(conquestPos));
		if(nbt.isEmpty()) {
			return new ExtendedConquestRegion(conquestPos);
		}
		ExtendedConquestRegion loadedRegion = ExtendedConquestRegion.loadFromNBT(nbt);
		if(!conquestPos.equals(loadedRegion.getConquestPos())) {
			ExtendedLog.warn("Mismatched region position loaded at {}. Correcting key position.", conquestPos);
			loadedRegion.setConquestPos(conquestPos);
		}
		return loadedRegion;
	}

	private void lazyLoadConquestData() {
		if(!lazyLoadedData) {
			if(this.holder.getSide().isServer() && conquestFilesFolder != null && conquestFilesFolder.exists() && conquestFilesFolder.isDirectory()) {
				File[] files = conquestFilesFolder.listFiles((folder, name) -> name.endsWith(".dat"));
				if(files != null) {
					for(File file : files) {
						String dataFile = file.getName();
						String[] cords = dataFile.substring(0, dataFile.length() - 4).split("\\.");
						if(cords.length == 2) {
							try {
								int x = Integer.parseInt(cords[0]);
								int z = Integer.parseInt(cords[1]);
								ExtendedConquestPos pos = new ExtendedConquestPos(x, z);
								conquestMap.computeIfAbsent(pos, this::loadConquestSquare);
							} catch (NumberFormatException e) {
								ExtendedLog.warn("Failed to parse conquest pos from filename: " + dataFile);
							}
						}
					}
				}
			}
			lazyLoadedData = true;
		}
	}
	@Override
	public void loadDataServer(CompoundNBT pTag, MinecraftServer server) {
		conquestFilesFolder = ExtendedIOUtils.getDirOrMake(new File(ExtendedIOUtils.getDirInServer(ExtendedIOUtils.EXTENDED_FOLDER, server, true), "conquest_regions"));
		conquestDataFile = new File(ExtendedIOUtils.getDirInServer(ExtendedIOUtils.EXTENDED_FOLDER, server, true), "CONQUEST.dat");
		conquestMap.clear();
		lazyLoadedData=false;
		CompoundNBT nbt = ExtendedIOUtils.load(conquestDataFile);
		if(nbt.contains("conquest_scale")) {
			gridSquareScale=nbt.getInt("conquest_scale");
		}
		if(nbt.contains("conquest_spread")) {
			gridRadialSpread=nbt.getInt("conquest_spread");
		}
		if(nbt.contains("conquest_increase_rate")) {
			globalConquestIncreaseRate=nbt.getFloat("conquest_increase_rate");
		}
		if(nbt.contains("conquest_decay_rate")) {
			globalConquestDecayRate=nbt.getFloat("conquest_decay_rate");
		}
		loadDataShared();
	}

	@Override
	public void loadDataClient() {
		loadDataShared();
	}

	private void loadDataShared() {
		MapSettingsManager mapSettings = MapSettingsManager.sidedInstance(holder.getSide());
		mapScale = mapSettings.getCurrentLoadedMap().getScalePower();
		mapOriginX = mapSettings.getCurrentLoadedMap().getOriginX();
		mapOriginZ = mapSettings.getCurrentLoadedMap().getOriginZ();
	}

	public void sendConquestDataToClient(ServerPlayerEntity pPlayer) {
		LOTRPlayerData playerData = LOTRLevelData.getSidedData(pPlayer);
		Faction pedegeFaction = playerData.getAlignmentData().getPledgeFaction();
		if(pedegeFaction!=null) {
			lazyLoadConquestData();
			long now = System.currentTimeMillis();
			for (ExtendedConquestRegion region : conquestMap.values()) {
				region.applyConquestDecay(false, now);
			}
			ExtendedPacketHandler.sendToClient(ExtendedSConquestDataPacket.forData(gridSquareScale, conquestMap), pPlayer);
		}else {
			ExtendedPacketHandler.sendToClient(ExtendedSConquestDataPacket.makeNotPledged(), pPlayer);
		}
	}

	public void receiveConquestDataOnClient(ExtendedSConquestDataPacket pPacket) {
		this.gridSquareScale = pPacket.getConquestScale();
		this.conquestMap.clear();
		this.conquestMap.putAll(pPacket.getConquestMap());
	}

	@OnlyIn(value = Dist.CLIENT)
	public boolean isPledged() {
		return isPledged;
	}

	@OnlyIn(value = Dist.CLIENT)
	public void setPledged(boolean isPledged) {
		this.isPledged = isPledged;
	}

	@Override
	protected void clearData() {
		conquestMap.clear();
		conquestFilesFolder=null;
		conquestDataFile=null;
		lazyLoadedData=false;
	}

	@Override
	public void saveData(CompoundNBT pTag) {
		//TODO figure out a less expensive way to handle this
		for(Entry<ExtendedConquestPos, ExtendedConquestRegion> regions : conquestMap.entrySet()) {
			if (regions.getValue().needsSave()) {
				ExtendedIOUtils.save(getConquestDatafile(regions.getKey()), regions.getValue().save());
			}
		}
		saveDataFile();
	}

	public void saveDataFile() {
		CompoundNBT nbt = new CompoundNBT();
		nbt.putInt("conquest_scale", gridSquareScale);
		nbt.putInt("conquest_spread", gridRadialSpread);
		nbt.putFloat("conquest_increase_rate", globalConquestIncreaseRate);
		nbt.putFloat("conquest_decay_rate", globalConquestDecayRate);
		ExtendedIOUtils.save(conquestDataFile, nbt);
	}

	private File getConquestDatafile(ExtendedConquestPos conquestPos) {
		return new File(conquestFilesFolder, conquestPos.getPosX() + "." + conquestPos.getPosZ() + ".dat");
	}
}