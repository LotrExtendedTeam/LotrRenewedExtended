package com.github.maximuslotro.lotrrextended.common.world.biome;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Consumer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.common.enums.ExtendedBanditChance;
import com.github.maximuslotro.lotrrextended.common.enums.ExtendedInvasionChance;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedHiredUnitProfile;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import lotr.common.world.ExtendedInvasions;
import net.minecraft.entity.EntityType;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;

public class ExtendedBiomeInformation {
	public static final ExtendedBiomeInformation EMPTY = new ExtendedBiomeInformation(LotrExtendedMod.EMPTY, 1.0f, ExtendedBanditChance.NONE, Collections.emptyMap(), Collections.emptyList());
	private final ResourceLocation biomeID;
	private final float conquestRate;
	private Biome cachedBiome;
	private ExtendedBanditChance banditSpawnChance;
	private final Map<ExtendedInvasions, ExtendedInvasionChance> invasionData;
	private final List<ExtendedWeightedTraderData> wanderingTraderChances;

	public ExtendedBiomeInformation(ResourceLocation pBiomeID, float pConquestRate, ExtendedBanditChance pBanditSpawnChance,
			Map<ExtendedInvasions, ExtendedInvasionChance> pInvasionData, List<ExtendedWeightedTraderData> pWanderingTraderChances) {
		this.biomeID = pBiomeID;
		this.conquestRate = pConquestRate;
		this.banditSpawnChance = pBanditSpawnChance;
		this.invasionData = pInvasionData;
		this.wanderingTraderChances = pWanderingTraderChances;
	}

	public ResourceLocation getBiomeId() {
		return biomeID;
	}

	public float getConquestRate() {
		return conquestRate;
	}

	public ExtendedBanditChance getBanditChance() {
		return banditSpawnChance;
	}

	public Map<ExtendedInvasions, ExtendedInvasionChance> getInvasionMap() {
		return invasionData;
	}

	public List<ExtendedWeightedTraderData> getTraderMap() {
		return wanderingTraderChances;
	}

	public boolean isDummy() {
		return biomeID==LotrExtendedMod.EMPTY;
	}

	public @Nullable Biome getBiome() {
		if(biomeID==LotrExtendedMod.EMPTY) {
			throw new IllegalArgumentException("Cannot retrieve biome for dummy biome information! Use isDummy()");
		}
		if(cachedBiome==null) {
			cachedBiome = getBiomeFromID(biomeID);
		}
		return cachedBiome;
	}

	public static class Serializer implements JsonDeserializer<ExtendedBiomeInformation>, JsonSerializer<ExtendedBiomeInformation> {
		@Override
		public ExtendedBiomeInformation deserialize(JsonElement json, Type p_deserialize_2_, JsonDeserializationContext context) throws JsonParseException {
			JsonObject jsonobject = JSONUtils.convertToJsonObject(json, "ExtendedBiomeInformation");
			String id = jsonobject.get("id").getAsString();
			float conquestRate = JSONUtils.getAsFloat(jsonobject, "conquest_rate", 1.0f);
			ExtendedBanditChance banditChance = ExtendedBanditChance.byName(JSONUtils.getAsString(jsonobject, "bandit_chance", "none"));
			Map<ExtendedInvasions, ExtendedInvasionChance> invasionData = new HashMap<>();
			if(jsonobject.has("invasion_data")) {
				JsonObject invasionMapObject = JSONUtils.getAsJsonObject(jsonobject, "invasion_data");
				for(Entry<String, JsonElement> entry : invasionMapObject.entrySet()) {
					Optional<ExtendedInvasions> invasion = ExtendedInvasions.fromTypeKey(new ResourceLocation(entry.getKey()));
					if(invasion.isPresent()) {
						ExtendedInvasionChance chance = ExtendedInvasionChance.valueOf(entry.getValue().getAsString().toUpperCase());
						invasionData.put(invasion.get(), chance);
					}
				}
			}
			List<ExtendedWeightedTraderData> wanderingTraderChances = new ArrayList<>();
			if(jsonobject.has("trader_data")) {
				JsonObject traderMapObject = JSONUtils.getAsJsonObject(jsonobject, "trader_data");
				for(Entry<String, JsonElement> entry : traderMapObject.entrySet()) {
					EntityType<?> traderType = ExtendedHiredUnitProfile.getEntityTypeFromString(entry.getKey());
					if (traderType == null) {
						ExtendedLog.warn("Failed to load trader type: {}", entry.getKey());
						continue;
					}
					int chance = JSONUtils.convertToInt(entry.getValue(), "traderChance");
					if(chance<=0) {
						ExtendedLog.warn("Can't set {} trader chance less than 1, chance set to 1", entry.getKey());
					}
					wanderingTraderChances.add(new ExtendedWeightedTraderData(chance, traderType));
				}
			}
			return new ExtendedBiomeInformation(new ResourceLocation(id), conquestRate, banditChance, invasionData, wanderingTraderChances);
		}
		@Override
		public JsonElement serialize(ExtendedBiomeInformation biomeInformation, Type p_serialize_2_, JsonSerializationContext context) {
			JsonObject jsonObject = new JsonObject();
			jsonObject.addProperty("id", biomeInformation.getBiomeId().toString());
			jsonObject.addProperty("conquest_rate", biomeInformation.getConquestRate());
			jsonObject.addProperty("bandit_chance", biomeInformation.getBanditChance().toString());
			JsonObject invasionMapObject = new JsonObject();
			for(Entry<ExtendedInvasions, ExtendedInvasionChance> invasion : biomeInformation.getInvasionMap().entrySet()) {
				invasionMapObject.addProperty( invasion.getKey().getTypeKey().toString(), invasion.getValue().toString());
			}
			jsonObject.add("invasion_data", invasionMapObject);
			JsonObject tradersMapObject = new JsonObject();
			Map<String, Integer> wanderingTraderChancesSorted = new TreeMap<>();
			for(ExtendedWeightedTraderData trader : biomeInformation.getTraderMap()) {
				wanderingTraderChancesSorted.put(trader.getTraderType().getRegistryName().toString(), trader.weight);
			}
			for(Entry<String, Integer> trader : wanderingTraderChancesSorted.entrySet()) {
				tradersMapObject.addProperty(trader.getKey(), trader.getValue());
			}
			jsonObject.add("trader_data", tradersMapObject);
			return jsonObject;
		}
	}
	public static class Builder {
		private final ResourceLocation biomeID;
		private float conquestRate = 1.0f;
		private ExtendedBanditChance banditSpawnChance = ExtendedBanditChance.NONE;
		private Map<ExtendedInvasions, ExtendedInvasionChance> invasionData = new TreeMap<>();
		private final Map<EntityType<?>, Integer> wanderingTraderChances = new TreeMap<>(Comparator.comparing(t -> Objects.toString(t.getRegistryName(), ""),  Comparator.naturalOrder()));

		public Builder(ResourceLocation pBiomeID) {
			this.biomeID = pBiomeID;
		}

		public Builder parent(ExtendedBiomeInformation biomeInformation) {
			conquestRate = biomeInformation.getConquestRate();
			banditSpawnChance = biomeInformation.getBanditChance();
			invasionData = biomeInformation.getInvasionMap();
			for(ExtendedWeightedTraderData entry : biomeInformation.getTraderMap()) {
				wanderingTraderChances.put(entry.getTraderType(), entry.weight);
			}
			return this;
		}

		public Builder setConquestRate(float rate) {
			conquestRate = rate;
			return this;
		}

		public Builder setBanditChance(ExtendedBanditChance pChance) {
			banditSpawnChance = pChance;
			return this;
		}

		public Builder clearInvasions() {
			invasionData.clear();
			return this;
		}

		public Builder addInvasion(ExtendedInvasions invasion, ExtendedInvasionChance chance) {
			invasionData.put(invasion, chance);
			return this;
		}

		public Builder addTrader(RegistryObject<EntityType<?>> traderType, int chance) {
			return addTrader(traderType.get(), chance);
		}
		public Builder addTrader(EntityType<?> traderType, int chance) {
			if(chance<=0) {
				ExtendedLog.warn("Can't set {} trader chance less than 1", traderType.getRegistryName().toString());
			}
			wanderingTraderChances.put(traderType, chance);
			return this;
		}
		public Builder clearTraders() {
			wanderingTraderChances.clear();
			return this;
		}

		public ExtendedBiomeInformation save(Consumer<ExtendedBiomeInformation> pConsumer) {
			List<ExtendedWeightedTraderData> wanderingTraderChancesList = new ArrayList<>();
			for(Entry<EntityType<?>, Integer> entry : wanderingTraderChances.entrySet()) {
				wanderingTraderChancesList.add(new ExtendedWeightedTraderData(entry.getValue(), entry.getKey()));
			}
			ExtendedBiomeInformation spawner = new ExtendedBiomeInformation(biomeID, conquestRate, banditSpawnChance, invasionData, wanderingTraderChancesList);
			pConsumer.accept(spawner);
			return spawner;
		}
	}
	@Nullable
	public static Biome getBiomeFromID(ResourceLocation biomeID) {
		return ForgeRegistries.BIOMES.getValue(biomeID);
	}

	public static class ExtendedWeightedTraderData extends WeightedRandom.Item {
		final @Nonnull EntityType<?> traderType;

		private ExtendedWeightedTraderData(int weight, @Nonnull EntityType<?> pTraderType){
			super(weight);
			this.traderType = pTraderType;
		}
		@Nonnull
		public EntityType<?> getTraderType() {
			return traderType;
		}
	}
}