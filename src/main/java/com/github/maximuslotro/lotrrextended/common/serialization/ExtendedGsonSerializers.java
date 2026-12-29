package com.github.maximuslotro.lotrrextended.common.serialization;

import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitEquipmentItem;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitEquipmentPool;

import java.lang.reflect.Type;

import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedCaptainProfile;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitProfile;
import com.github.maximuslotro.lotrrextended.common.signprocessors.ExtendedSignTextList;
import com.github.maximuslotro.lotrrextended.common.spawners.ExtendedSpawnerBoundsEntry;
import com.github.maximuslotro.lotrrextended.common.spawners.ExtendedStructureEntitySpawner;
import com.github.maximuslotro.lotrrextended.common.spawners.ExtendedStructureEntitySpawnerEntry;
import com.github.maximuslotro.lotrrextended.common.traders.ExtendedTraderProfile;
import com.github.maximuslotro.lotrrextended.common.traders.pools.ExtendedTraderPoolItem;
import com.github.maximuslotro.lotrrextended.common.utils.world.ExtendedChunkDeleteManager;
import com.github.maximuslotro.lotrrextended.common.world.biome.ExtendedBiomeInformation;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import net.minecraft.loot.BinomialRange;
import net.minecraft.loot.ConstantRange;
import net.minecraft.loot.IntClamper;
import net.minecraft.loot.RandomValueRange;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.ChunkPos;

public class ExtendedGsonSerializers {
	public static GsonBuilder createConditionSerializer() {
		return new GsonBuilder()
			.registerTypeAdapter(RandomValueRange.class, new RandomValueRange.Serializer())
			.registerTypeAdapter(BinomialRange.class, new BinomialRange.Serializer())
			.registerTypeAdapter(ConstantRange.class, new ConstantRange.Serializer())
			.registerTypeAdapter(IntClamper.class, new IntClamper.Serializer());
	}

	public static GsonBuilder createStructureSpawnerSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedStructureEntitySpawnerEntry.class, new ExtendedStructureEntitySpawnerEntry.Serializer())
			.registerTypeAdapter(ExtendedStructureEntitySpawner.class, new ExtendedStructureEntitySpawner.Serializer())
			.registerTypeAdapter(ExtendedSpawnerBoundsEntry.class, new ExtendedSpawnerBoundsEntry.Serializer());
	}

	public static GsonBuilder createHiredUnitSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedHiredUnitEquipmentPool.class, new ExtendedHiredUnitEquipmentPool.Serializer())
			.registerTypeAdapter(ExtendedHiredUnitEquipmentItem.class, new ExtendedHiredUnitEquipmentItem.Serializer())
			.registerTypeAdapter(ExtendedHiredUnitProfile.class, new ExtendedHiredUnitProfile.Serializer());
	}

	public static GsonBuilder createCaptainSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedCaptainProfile.class, new ExtendedCaptainProfile.Serializer());
	}

	public static GsonBuilder createSignTextSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedSignTextList.class, new ExtendedSignTextList.Serializer())
			.registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer());
	}

	public static GsonBuilder createTraderSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedTraderProfile.class, new ExtendedTraderProfile.Serializer())
			.registerTypeAdapter(ExtendedTraderPoolItem.class, new ExtendedTraderPoolItem.Serializer());
	}

	public static GsonBuilder createBiomeInformationSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ExtendedBiomeInformation.class, new ExtendedBiomeInformation.Serializer());
	}

	public static GsonBuilder createDeleatableChunkSerializer() {
		return createConditionSerializer()
			.registerTypeAdapter(ChunkPos.class, new ChunkPosSerializer())
			.registerTypeAdapter(ExtendedChunkDeleteManager.DeletionQueueData.class, new ExtendedChunkDeleteManager.Serializer());
	}

	public static class ChunkPosSerializer implements JsonDeserializer<ChunkPos>, JsonSerializer<ChunkPos> {
		@Override
		public ChunkPos deserialize(JsonElement json, Type p_deserialize_2_, JsonDeserializationContext context) throws JsonParseException {
			JsonObject jsonobject = JSONUtils.convertToJsonObject(json, "ChunkPosSerializer");
			return ExtendedJsonSerializers.deserializeChunkPos(jsonobject);
		}
		@Override
		public JsonElement serialize(ChunkPos chunkList, Type p_serialize_2_, JsonSerializationContext context) {
			return ExtendedJsonSerializers.serializeChunkPos(chunkList);
		}
	}
}
