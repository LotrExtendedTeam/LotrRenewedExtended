package com.github.maximuslotro.lotrrextended.common.world.gen.tree;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;

import net.minecraft.world.gen.foliageplacer.FoliagePlacerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ExtendedFoilagePlacers {
	public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS = DeferredRegister.create(ForgeRegistries.FOLIAGE_PLACER_TYPES, LotrExtendedMod.MODID);
	public static RegistryObject<FoliagePlacerType<BananaFoliagePlacer>> BANANA_FOLIAGE = FOLIAGE_PLACERS.register("banana_foliage_placer", () -> new FoliagePlacerType<>(BananaFoliagePlacer.CODEC));

	public static void register(IEventBus bus) {
		FOLIAGE_PLACERS.register(bus);
	}
}