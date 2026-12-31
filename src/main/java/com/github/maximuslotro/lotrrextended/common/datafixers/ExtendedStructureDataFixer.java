package com.github.maximuslotro.lotrrextended.common.datafixers;

import java.util.Optional;

import com.github.maximuslotro.lotrrextended.ExtendedLog;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.command.arguments.BlockStateParser;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.state.Property;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;

public class ExtendedStructureDataFixer {
	public static boolean remapUsingExtendedMappings(CompoundNBT root) throws IllegalArgumentException {
		boolean changed = false;
		if(root.contains("palette", 9)) {
			ListNBT palette = root.getList("palette", 10);
			for(int i = 0; i < palette.size(); i++) {
				if(remapBlockState(palette.getCompound(i))) {
					changed=true;
				}
			}
		}
		if(root.contains("blocks", 9)) {
			ListNBT blocks = root.getList("blocks", 10);
			for(int i = 0; i < blocks.size(); i++) {
				CompoundNBT entry = blocks.getCompound(i);
				if(!entry.contains("nbt", 10)) {
					continue;
				}
				CompoundNBT tileNbt = entry.getCompound("nbt");
				if(tileNbt.contains("id", 8)) {
					String oldId = tileNbt.getString("id");
					String newId = ExtendedMissingMappings.resolveBlockEntity(oldId);
					if(newId != null && !newId.equals(oldId)) {
						tileNbt.putString("id", newId);
						changed = true;
					}
				}
				// Container tile entities (chests, barrels, hoppers, etc.)
				if(remapItemStackList(tileNbt, "Items")) {
					changed = true;
				}
				// Lecterns
				if(remapItemStackTag(tileNbt, "Book")) {
					changed = true;
				}
				// Plates
				if(remapItemStackTag(tileNbt, "FoodItem")) {
					changed = true;
				}
				// Vessels
				if(remapItemStackTag(tileNbt, "DrinkItem")) {
					changed = true;
				}
				// Large Pots & Weaponracks old
				if(remapItemStackTag(tileNbt, "contained_item")) {
					changed = true;
				}
				// Large Pots & Weaponrack new
				if(remapItemStackTag(tileNbt, "Item")) {
					changed = true;
				}
				// Jigsaw block
				if(remapBlockStateStringReader(tileNbt, "final_state")) {
					changed = true;
				}
			}
		}
		if(root.contains("entities", 9)) {
			ListNBT entities = root.getList("entities", 10);
			for(int i = 0; i < entities.size(); i++) {
				CompoundNBT entry = entities.getCompound(i);
				if(!entry.contains("nbt", 10)) continue;
				CompoundNBT entityNbt = entry.getCompound("nbt");
				if(!entityNbt.contains("id", 8)) continue;
				ResourceLocation oldId = new ResourceLocation(entityNbt.getString("id"));
				EntityType<?> newEntity = ExtendedMissingMappings.resolveEntity(oldId);
				if(newEntity != null && newEntity.getRegistryName() != null) {
					ResourceLocation newId = newEntity.getRegistryName();
					if(!newId.equals(oldId)) {
						entityNbt.putString("id", newId.toString());
						changed = true;
					}
				}
				if(remapItemStackList(entityNbt, "HandItems")) changed = true;
				if(remapItemStackList(entityNbt, "ArmorItems")) changed = true;
				if(remapItemStackList(entityNbt, "Items")) changed = true;
				if(remapItemStackTag(entityNbt, "Item")) changed = true;
			}
		}
		return changed;
	}

	private static boolean remapBlockState(CompoundNBT pBlockStateNbt) {
		ResourceLocation oldId = ResourceLocation.tryParse(pBlockStateNbt.getString("Name"));
		Block newBlock = ExtendedMissingMappings.resolveBlock(oldId);
		if(newBlock == null || newBlock.getRegistryName() == null) {
			return false;
		}
		ResourceLocation newId = newBlock.getRegistryName();
		if(newId.equals(oldId)) {
			return false;
		}
		pBlockStateNbt.putString("Name", newId.toString());
		if(pBlockStateNbt.contains("Properties", Constants.NBT.TAG_COMPOUND)) {
			CompoundNBT oldProps = pBlockStateNbt.getCompound("Properties");
			CompoundNBT filteredProps = filterPropertiesForBlock(newBlock, oldProps);
			if(filteredProps.isEmpty()) {
				pBlockStateNbt.remove("Properties");
			} else {
				pBlockStateNbt.put("Properties", filteredProps);
			}
		}
		return true;
	}

	private static boolean remapBlockStateStringReader(CompoundNBT pTileEntityNBT, String blockStateString) throws IllegalArgumentException {
		String encodedBlockAndState = pTileEntityNBT.getString(blockStateString);
		StringReader encodedStringReader = new StringReader(encodedBlockAndState);
		ResourceLocation oldId;
		try {
			oldId = ResourceLocation.read(encodedStringReader);
		} catch(CommandSyntaxException e) {
			ExtendedLog.warn("Invalid block ID in {}: {}", encodedStringReader, e.getMessage());
			throw new IllegalArgumentException("Invalid block ID in final_state: " + encodedBlockAndState, e);
		}
		Block newBlock = ExtendedMissingMappings.resolveBlock(oldId);
		if(newBlock == null || newBlock.getRegistryName() == null) {
			return false;
		}
		ResourceLocation newId = newBlock.getRegistryName();
		if(newId.equals(oldId)) {
			return false;
		}
		String remainder = encodedBlockAndState.substring(encodedStringReader.getCursor());
		String remapped = newId + remainder;
		pTileEntityNBT.putString(blockStateString, remapped);
		tryParseBlockState(remapped, oldId);
		return true;
	}

	private static void tryParseBlockState(String encoded, ResourceLocation oldId) throws IllegalArgumentException {
		BlockStateParser parser = new BlockStateParser(new StringReader(encoded), false);
		try {
			parser.parse(true);
			if(parser.getState() == null) {
				throw new IllegalArgumentException("Parsed null blockstate for " + encoded +" for old id: "+oldId.toString());
			}
		} catch(CommandSyntaxException e) {
			throw new IllegalArgumentException("Blockstate validation failed for " + encoded + ": " + e.getMessage() +" for old id: "+oldId.toString(), e);
		}
	}

	private static <T extends Comparable<T>> CompoundNBT filterPropertiesForBlock(Block targetBlock, CompoundNBT oldProps) {
		StateContainer<Block, BlockState> container = targetBlock.getStateDefinition();
		CompoundNBT result = new CompoundNBT();
		for(String key : oldProps.getAllKeys()) {
			Property<?> rawProp = container.getProperty(key);
			if(rawProp == null) {
				ExtendedLog.warn("Skipping missing property {} for {}", key, targetBlock.getRegistryName().toString());
				continue;
			}
			INBT rawValue = oldProps.get(key);
			if(rawValue == null || rawValue.getId() != Constants.NBT.TAG_STRING) {
				ExtendedLog.warn("Skipping invalid property {} for {}", key, targetBlock.getRegistryName().toString());
				continue;
			}
			@SuppressWarnings("unchecked")
			Property<T> prop = (Property<T>) rawProp;
			String valueStr = rawValue.getAsString();
			Optional<T> parsed = prop.getValue(valueStr);
			if(parsed.isPresent()) {
				result.putString(key, prop.getName(parsed.get()));
			}else {
				ExtendedLog.warn("Skipping malformed property {}:{} for {}", key, valueStr,targetBlock.getRegistryName().toString());

			}
		}
		return result;
	}
	private static boolean remapItemStackList(CompoundNBT entityNbt, String listKey) {
		if(!entityNbt.contains(listKey, 9)) {
			return false;
		}
		boolean changed = false;
		ListNBT list = entityNbt.getList(listKey, 10);
		for(int i = 0; i < list.size(); i++) {
			if(remapItemId(list.getCompound(i))) {
				changed = true;
			}
		}
		return changed;
	}

	private static boolean remapItemStackTag(CompoundNBT entityNbt, String tagKey) {
		if(!entityNbt.contains(tagKey, 10)) {
			return false;
		}
		return remapItemId(entityNbt.getCompound(tagKey));
	}

	private static boolean remapItemId(CompoundNBT stackNbt) {
		if(!stackNbt.contains("id", 8)) {
			return false;
		}
		String rawId = stackNbt.getString("id");
		if(rawId.isEmpty() || "minecraft:air".equals(rawId)) {
			return false;
		}
		ResourceLocation oldId = ResourceLocation.tryParse(rawId);
		if(oldId == null) {
			return false;
		}
		Item newItem = ExtendedMissingMappings.resolveItem(oldId);
		if(newItem != null && newItem.getRegistryName() != null) {
			ResourceLocation newId = newItem.getRegistryName();
			if(!newId.equals(oldId)) {
				stackNbt.putString("id", newId.toString());
				return true;
			}
		}
		return false;
	}
}
