package com.github.maximuslotro.lotrrextended.common.init;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ExtendedSounds {
	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, LotrExtendedMod.MODID);
	public static final RegistryObject<SoundEvent> HORN_BLOW = register("item.horn_blow");
	public static final RegistryObject<SoundEvent> TRADE = register("event.trade");
	public static final RegistryObject<SoundEvent> DUCK_DEATH = register("entity.duck.death");
	public static final RegistryObject<SoundEvent> DUCK_HURT = register("entity.duck.hurt");
	public static final RegistryObject<SoundEvent> DUCK_AMBIANT = register("entity.duck.idle");
	public static final RegistryObject<SoundEvent> DUCK_STEP = register("entity.duck.step");
	public static final RegistryObject<SoundEvent> DUCK_EGG = register("entity.duck.egg");
	public static final RegistryObject<SoundEvent> BASKET_OPEN = register("block.reed_basket.open");
	public static final RegistryObject<SoundEvent> BASKET_CLOSE = register("block.reed_basket.close");
	public static final RegistryObject<SoundEvent> STONE_CHEST_OPEN = register("block.stone_chest.open");
	public static final RegistryObject<SoundEvent> STONE_CHEST_CLOSE = register("block.stone_chest.close");
	public static final RegistryObject<SoundEvent> MILLSTONE_GRINDING = register("block.stone_grinder.grinding");
	public static final RegistryObject<SoundEvent> CHEESE_SLICE = register("block.cheese_wheel.slice");
	public static final RegistryObject<SoundEvent> CONQUEST_TABLE_OPEN = register("block.conquest_table.open");
	public static final RegistryObject<SoundEvent> POT_FILLED = register("block.pot.fill");

	public static final RegistryObject<SoundEvent> MOSS_BROKEN = register("block.moss.break");
	public static final RegistryObject<SoundEvent> MOSS_PLACED = register("block.moss.place");
	public static final RegistryObject<SoundEvent> MOSS_HIT = register("block.moss.hit");
	public static final RegistryObject<SoundEvent> MOSS_FALL = register("block.moss.fall");
	public static final RegistryObject<SoundEvent> MOSS_STEP = register("block.moss.step");

	public static final RegistryObject<SoundEvent> WIGHT_AMBIENCE = register("entity.wight.ambience");
	public static final RegistryObject<SoundEvent> WIGHT_SPAWN = register("entity.wight.spawn");
	public static final RegistryObject<SoundEvent> WIGHT_DEATH = register("entity.wight.death");

	public static final RegistryObject<SoundEvent> ROPE_BROKEN = register("block.rope.break");
	public static final RegistryObject<SoundEvent> ROPE_PLACED = register("block.rope.place");
	public static final RegistryObject<SoundEvent> ROPE_STEP = register("block.rope.step");

	public static final RegistryObject<SoundEvent> BOAR_AMBIENT = register("entity.boar.ambient");
	public static final RegistryObject<SoundEvent> BOAR_ANGRY = register("entity.boar.angry");
	public static final RegistryObject<SoundEvent> BOAR_ARMOR = register("entity.boar.armor");
	public static final RegistryObject<SoundEvent> BOAR_DEATH = register("entity.boar.death");
	public static final RegistryObject<SoundEvent> BOAR_EAT = register("entity.boar.eat");
	public static final RegistryObject<SoundEvent> BOAR_HURT = register("entity.boar.hurt");
	public static final RegistryObject<SoundEvent> BOAR_STEP = register("entity.boar.step");
	public static final RegistryObject<SoundEvent> BOAR_SADDLE = register("entity.boar.saddle");
	public static final RegistryObject<SoundEvent> BOAR_JUMPS = register("entity.boar.jump");
	
	public static final RegistryObject<SoundEvent> HEDGEHOG_AMBIENT = register("entity.hedgehog.ambient");
	public static final RegistryObject<SoundEvent> HEDGEHOG_DEATH = register("entity.hedgehog.death");
	//public static final RegistryObject<SoundEvent> HEDGEHOG_EAT = register("entity.hedgehog.eat", "Hedgehog eats");
	public static final RegistryObject<SoundEvent> HEDGEHOG_HURT = register("entity.hedgehog.hurt");

	public static final RegistryObject<SoundEvent> AUROCHS_AMBIENT = register("entity.aurochs.ambient");
	public static final RegistryObject<SoundEvent> AUROCHS_DEATH = register("entity.aurochs.death");
	public static final RegistryObject<SoundEvent> AUROCHS_HURT = register("entity.aurochs.hurt");

	public static final RegistryObject<SoundEvent> MATCH_USE = register("item.pocket_match.use");

	public static RegistryObject<SoundEvent> register(String name) {
		return SOUNDS.register(name, () -> new SoundEvent(new ResourceLocation(LotrExtendedMod.MODID, name)));
	}

	public static void register(IEventBus bus) {
		SOUNDS.register(bus);
	}
}
