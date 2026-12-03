package com.github.maximuslotro.lotrrextended.common.utils.world;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.github.maximuslotro.lotrrextended.common.serialization.ExtendedGsonSerializers;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedIOUtils;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.FolderName;

public class ExtendedChunkDeleteManager {
	private static final Gson GSON = ExtendedGsonSerializers.createDeleatableChunkSerializer().setPrettyPrinting().create();	
	public static Map<ResourceLocation, List<ChunkPos>> chunkDeleteMap = new HashMap<>();

	public static void addChunkForDeletion(ResourceLocation pDimension, ChunkPos pPos) {
		List<ChunkPos> queued = chunkDeleteMap.computeIfAbsent(pDimension, k -> new ArrayList<>());
		if(!queued.contains(pPos)) {
			queued.add(pPos);
		}
	}

	public static boolean removeChunkFromDeletion(ResourceLocation pDimension, ChunkPos pPos) {
		List<ChunkPos> queued = chunkDeleteMap.get(pDimension);
		if(queued == null) {
			return false;
		}
		boolean removed = queued.remove(pPos);
		if(queued.isEmpty()) {
			chunkDeleteMap.remove(pDimension);
		}
		return removed;
	}

	public static Set<ChunkPos> getQueuedChunks(ResourceLocation pDimension) {
		List<ChunkPos> queued = chunkDeleteMap.get(pDimension);
		return queued == null ? new HashSet<>() : new HashSet<>(queued);
	}

	public static int getTotalQueuedChunks() {
		int total = 0;
		for (List<ChunkPos> queued : chunkDeleteMap.values()) {
			if (queued != null) {
				total += queued.size();
			}
		}
		return total;
	}

	public static void onWorldStart(MinecraftServer pServer){
		File queueFile = getDefaultQueueFile(pServer);
		loadQueue(queueFile);

		long bytesFreed = 0L;
		int chunksDeleted = 0;
		Iterator<Entry<ResourceLocation, List<ChunkPos>>> dimIterator = chunkDeleteMap.entrySet().iterator();
		while(dimIterator.hasNext()) {
			Entry<ResourceLocation, List<ChunkPos>> dimMap = dimIterator.next();
			ResourceLocation dimKey = dimMap.getKey();
			Iterator<ChunkPos> posIterator = dimMap.getValue().iterator();
			while(posIterator.hasNext()) {
				ChunkPos chunkPos = posIterator.next();
				long newBytes = deleteChunk(pServer, dimKey, chunkPos);
				if(newBytes > 0L) {
					bytesFreed += newBytes;
					chunksDeleted += 1;
				}
				posIterator.remove();
			}
			if (dimMap.getValue().isEmpty()) {
				dimIterator.remove();
			}
		}
		if(chunksDeleted>0) {
			String freedFormatted = String.format("%.2f KB", bytesFreed / 1024.0);
			ExtendedLog.info("Successfully deleted {} chunks from disk. Freed {} of chunk data.", chunksDeleted, freedFormatted);
		}
		saveQueue(pServer);
	}

	public static long deleteChunk(MinecraftServer pServer, ResourceLocation pDimension, ChunkPos pPos) {
		File regionFolder = getRegionFolderForWorld(pServer, pDimension);
		File regionFilePath = ExtendedDeleatableRegionFile.getRegionFilePath(regionFolder, pPos);

		if(!Files.exists(regionFilePath.toPath())) {
			ExtendedLog.warn("Region file does not exist: {}", regionFilePath.getName());
			return 0L;
		}
		try(ExtendedDeleatableRegionFile regionFile = new ExtendedDeleatableRegionFile(regionFilePath, regionFolder, false)) {
			if(!regionFile.hasChunk(pPos)) {
				ExtendedLog.warn("Chunk {} does not exist in region storage.", pPos.toString());
				return 0;
			}
			return regionFile.deleteChunk(pPos);
		} catch(IOException e) {
			ExtendedLog.error("Failed to delete chunk: {}", e.getMessage());
			e.printStackTrace();
			return 0;
		}
	}

	public static File getRegionFolderForWorld(MinecraftServer server, ResourceLocation dimension) {
		File rootWorldDir = server.getWorldPath(FolderName.ROOT).toFile();
		if(dimension.equals(World.OVERWORLD.location())) {
			return new File(rootWorldDir, "region");
		} else if(dimension.equals(World.NETHER.location())) {
			return new File(rootWorldDir, "DIM-1/region");
		} else if(dimension.equals(World.END.location())) {
			return new File(rootWorldDir, "DIM1/region");
		} else {
			return new File(rootWorldDir, "dimensions/" + dimension.getNamespace() + "/" + dimension.getPath() + "/region");
		}
	}

	public static File getDefaultQueueFile(MinecraftServer server) {
		File extendedDir = ExtendedIOUtils.getDirInServer(ExtendedIOUtils.EXTENDED_FOLDER, server, true);
		return new File(extendedDir, "pending_chunk_deletions.json");
	}

	public static void saveQueue(MinecraftServer server) {
		File targetFile = getDefaultQueueFile(server);
		DeletionQueueData deletionData = new DeletionQueueData(chunkDeleteMap);
		try(BufferedWriter out = new BufferedWriter(new FileWriter(targetFile))) {
			GSON.toJson(deletionData, out);
		}
		catch(RuntimeException | Error | IOException e) {
			ExtendedLog.warn("Error saving chunk deletion {} ", targetFile.getAbsolutePath(), e);
		}
	}

	public static void loadQueue(File sourceFile) {
		chunkDeleteMap.clear();
		if(sourceFile == null || !Files.exists(sourceFile.toPath())) {
			return;
		}
		try(BufferedReader br = new BufferedReader(new FileReader(sourceFile))) {
			DeletionQueueData deletionDate = GSON.fromJson(br, DeletionQueueData.class);
			chunkDeleteMap.putAll(deletionDate.chunksByDimension);
		} catch(JsonParseException | IOException e) {
			ExtendedLog.warn("Error loading chunk deletion {} ", sourceFile.getAbsolutePath(), e);
		}
	}

	public static class DeletionQueueData {
		public final Map<ResourceLocation, List<ChunkPos>> chunksByDimension;
		public DeletionQueueData(Map<ResourceLocation, List<ChunkPos>> pChunkMap) {
			this.chunksByDimension = pChunkMap;
		}
	}

	public static class Serializer implements JsonDeserializer<DeletionQueueData>, JsonSerializer<DeletionQueueData> {
		@Override
		public DeletionQueueData deserialize(JsonElement json, Type p_deserialize_2_, JsonDeserializationContext context) throws JsonParseException {
			Map<ResourceLocation, List<ChunkPos>> result = new HashMap<>();
			if(json == null || json.isJsonNull()) {
				return new DeletionQueueData(result);
			}
			JsonObject jsonObject = JSONUtils.convertToJsonObject(json, "chunkDeleteMap");
			for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
				ResourceLocation dimension = ResourceLocation.tryParse(entry.getKey());
				if (dimension == null) {
					throw new JsonParseException("Invalid dimension ResourceLocation: " + entry.getKey());
				}
				result.put(dimension, Lists.newArrayList(JSONUtils.convertToObject(entry.getValue(), "chunk list entry", context, ChunkPos[].class)));

			}
			return new DeletionQueueData(result);
		}
		@Override
		public JsonElement serialize(DeletionQueueData data, Type p_serialize_2_, JsonSerializationContext context) {
			JsonObject jsonobject = new JsonObject();
			for(Entry<ResourceLocation, List<ChunkPos>> entry : data.chunksByDimension.entrySet()) {
				ResourceLocation dimension = entry.getKey();
				List<ChunkPos> positions = entry.getValue();
				if(dimension == null || positions == null || positions.isEmpty()) {
					continue;
				}
				jsonobject.add(dimension.toString(), context.serialize(positions));
			}
			return jsonobject;
		}
	}
}
