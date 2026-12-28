package com.github.maximuslotro.lotrextended.mixins.lotr.common.init;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import com.github.maximuslotro.lotrrextended.common.item.*;

import lotr.common.init.LOTRBlocks;
import lotr.common.init.LOTRItemGroups;
import lotr.common.init.LOTRItems;
import net.minecraft.item.Item;
import net.minecraft.item.Item.Properties;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

/**
 * Mixin for {@link LOTRItems} used to substitute custom item implementations
 * during item registration.
 */
@Mixin(LOTRItems.class)
public class MixinLOTRItems {
	/**
	 * Deferred item register exposed from the target class.
	 */
	@Final
	@Shadow(remap=false)
	public static DeferredRegister<Item> ITEMS;
	/**
	 * Adds a registered item ID to the creative tab ordering.
	 *
	 * @param itemId the registry ID of the item to order
	 */
	@Shadow(remap=false)
	public static void putItemInCreativeTabOrder(ResourceLocation itemId) {}
	/**
	 * Registers an item and places it into the creative tab ordering.
	 * 
	 * @reason Need to inject fixed classes
	 * @author Maximuslotro
	 * @param name the registry name of the item
	 * @param sup  a supplier providing the item instance
	 * @return the registered {@link RegistryObject} for the item
	 */
	@Overwrite(remap=false)
	private static RegistryObject<Item> regItem(String name, Supplier<? extends Item> sup) {
		//ExtendedStart
		if(name.equals("pocket_match")) {
			sup = () -> new ExtendedMatchItem(new Properties().tab(LOTRItemGroups.TOOLS));
		}else if(name.equals("keg")) {
			sup = () -> new ExtendedKegItem(LOTRBlocks.KEG.get(), new Properties().tab(LOTRItemGroups.UTIL));
		}
		//ExtendedEnd
		RegistryObject<Item> item = ITEMS.register(name, sup);
		putItemInCreativeTabOrder(item.getId());
		return item;
	}

	/**
	 * Registers a material item, swapping in custom item classes where needed.
	 * 
	 * @author maximuslotro
	 * @reason Handles overwriting renewed items with needed new classes
	 * @param name the registry name of the material item
	 * @return the registered {@link RegistryObject} for the material item
	 * */
	@Overwrite(remap = false)
	private static RegistryObject<Item> regMaterialItem(String name) {
		//ExtendedStart
		if(name.equals("gulduril")) {
			return regItem(name, () -> new ExtendedGuldurilItem(new Properties().tab(LOTRItemGroups.MATERIALS)));
		}
		if(name.equals("edhelvir")) {
			return regItem(name, () -> new ExtendedEdhelvirItem(new Properties().tab(LOTRItemGroups.MATERIALS)));
		}
		if(name.equals("copper_ingot")) {
			return regItem(name, () -> new ExtendedCopperIngotItem(new Properties().tab(LOTRItemGroups.MATERIALS)));
		}
		//ExtendedEnd
		return regItem(name, () -> new Item(new Properties().tab(LOTRItemGroups.MATERIALS)));
	}
}
