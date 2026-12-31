package com.github.maximuslotro.lotrrextended.common.datagen;

import java.util.ArrayList;
import java.util.List;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedSounds;

import net.minecraft.data.DataGenerator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SoundDefinition;
import net.minecraftforge.common.data.SoundDefinition.Sound;
import net.minecraftforge.common.data.SoundDefinitionsProvider;
import net.minecraftforge.fml.RegistryObject;

public class ExtendedSoundDefinitionsGenerator extends SoundDefinitionsProvider{
	private final String superModId;

	protected ExtendedSoundDefinitionsGenerator(DataGenerator generator, String modId, ExistingFileHelper helper) {
		super(generator, modId, helper);
		this.superModId = modId;
	}

	@Override
	public void registerSounds() {
		registerSound(ExtendedSounds.HORN_BLOW, spec().path("item/horns/short").variants(2).volume(0.4F).pitch(0.5F).subtitle("Horn blows"));
		registerSound(ExtendedSounds.TRADE, spec().variants(4).subtitle("Coins jingle"));

		registerSound(ExtendedSounds.DUCK_AMBIANT, spec().variants(4).subtitle("Duck quacks"));
		registerSound(ExtendedSounds.DUCK_HURT, spec().subtitle("Duck hurts"));
		registerSound(ExtendedSounds.DUCK_DEATH, spec().subtitle("Duck dies"));
		registerSound(ExtendedSounds.DUCK_STEP, spec().variants(3).subtitleKey("subtitles.block.generic.footsteps"));
		registerSound(ExtendedSounds.DUCK_EGG, spec().path(new ResourceLocation("mob/chicken/plop")).subtitle("Duck plops").setVanillaHandeling());

		registerSound(ExtendedSounds.BASKET_OPEN, spec().subtitle("Reed basket opens"));
		registerSound(ExtendedSounds.BASKET_CLOSE, spec().subtitle("Reed basket closes"));
		registerSound(ExtendedSounds.STONE_CHEST_OPEN, spec().subtitle("Stone chest opens"));
		registerSound(ExtendedSounds.STONE_CHEST_CLOSE, spec().subtitle("Stone chest closes"));
		registerSound(ExtendedSounds.CHEESE_SLICE, spec().subtitle("Cheese Wheel sliced"));
		registerSound(ExtendedSounds.MILLSTONE_GRINDING, spec().variants(2).attenuationDistance(8).subtitle("Stone Grinder grinds"));

		registerSound(ExtendedSounds.MOSS_BROKEN, spec().path("block/moss/place").variants(5).volume(0.93F).pitch(0.8F).attenuationDistance(16).subtitleKey("subtitles.block.generic.break"));
		registerSound(ExtendedSounds.MOSS_PLACED, spec().variants(5).volume(0.93F).pitch(0.8F).attenuationDistance(16).subtitleKey("subtitles.block.generic.place"));
		registerSound(ExtendedSounds.MOSS_HIT, spec().path("block/moss/step").variants(6).volume(0.25F).pitch(0.25F).attenuationDistance(16).subtitleKey("subtitles.block.generic.hit"));
		registerSound(ExtendedSounds.MOSS_FALL, spec().path("block/moss/step").variants(6).volume(0.5F).pitch(0.5F).attenuationDistance(16));
		registerSound(ExtendedSounds.MOSS_STEP, spec().variants(6).volume(0.15F).pitch(1.0F).attenuationDistance(16).subtitleKey("subtitles.block.generic.footsteps"));

		registerSound(ExtendedSounds.WIGHT_AMBIENCE, spec().variants(4).subtitle("Creepy noises"));
		registerSound(ExtendedSounds.WIGHT_SPAWN, spec().variants(2).subtitle("Wight spawns"));
		registerSound(ExtendedSounds.WIGHT_DEATH, spec().variants(3).subtitle("Wight death"));

		registerSound(ExtendedSounds.ROPE_BROKEN, spec().variants(2).subtitleKey("subtitles.block.generic.break"));
		registerSound(ExtendedSounds.ROPE_PLACED, spec().variants(1).subtitleKey("subtitles.block.generic.place"));
		registerSound(ExtendedSounds.ROPE_STEP, spec().variants(2).subtitleKey("subtitles.block.generic.footsteps"));

		registerSound(ExtendedSounds.CONQUEST_TABLE_OPEN, spec());
		registerSound(ExtendedSounds.POT_FILLED, spec().variants(2));

		registerSound(ExtendedSounds.BOAR_AMBIENT, spec().variants(4).subtitle("Boar snorts"));
		registerSound(ExtendedSounds.BOAR_ANGRY, spec().subtitle("Boar huffs"));
		registerSound(ExtendedSounds.BOAR_ARMOR, spec().path(new ResourceLocation("mob/horse/armor")).subtitle("Boar armor equips").setVanillaHandeling());
		registerSound(ExtendedSounds.BOAR_DEATH, spec().variants(3).subtitle("Boar dies"));
		registerSound(ExtendedSounds.BOAR_EAT, spec().variants(3).subtitle("Boar eats"));
		registerSound(ExtendedSounds.BOAR_HURT, spec().subtitle("Boar hurts"));
		registerSound(ExtendedSounds.BOAR_JUMPS, spec().path(new ResourceLocation("mob/horse/jump")).subtitle("Boar jumps").setVanillaHandeling());
		registerSound(ExtendedSounds.BOAR_STEP, spec().variants(4).subtitleKey("subtitles.block.generic.footsteps"));
		registerSound(ExtendedSounds.BOAR_SADDLE, spec().path(new ResourceLocation("mob/horse/leather")).subtitleKey("subtitles.entity.horse.saddle").setVanillaHandeling());

		registerSound(ExtendedSounds.HEDGEHOG_AMBIENT, spec().path("entity/hedgehog/sniff").variants(3).subtitle("Hedgehog sniffs"));
		registerSound(ExtendedSounds.HEDGEHOG_DEATH, spec().variants(2).subtitle("Hedgehog dies"));
		// registerSound(ExtendedSounds.HEDGEHOG_EAT, spec().variants(3).subtitle("Hedgehog eats"));
		registerSound(ExtendedSounds.HEDGEHOG_HURT, spec().variants(4).subtitle("Hedgehog hurts"));

		registerSound(ExtendedSounds.AUROCHS_AMBIENT, spec().variants(3).subtitle("Aurochs moos"));
		registerSound(ExtendedSounds.AUROCHS_DEATH, spec().subtitle("Aurochs dies"));
		registerSound(ExtendedSounds.AUROCHS_HURT, spec().subtitle("Aurochs hurts"));

		registerSound(ExtendedSounds.MATCH_USE, spec().path(new ResourceLocation("fire/ignite")).subtitle("Match Strikes").setVanillaHandeling());
	}

	private void registerSound(RegistryObject<SoundEvent> soundObj, SoundSpec spec) {
		String eventPath = soundObj.getId().getPath();
		ResourceLocation targetSoundFile = spec.soundPath != null ? spec.soundPath : new ResourceLocation(superModId, eventPath.replace('.', '/'));

		List<Sound> sounds = new ArrayList<>();
		for(int i = 1; i <= spec.variants; i++) {
			if(spec.variants==1 && spec.vanillaHandeling) {
				sounds.add(applyOptions(sound(new ResourceLocation(targetSoundFile.getNamespace(), targetSoundFile.getPath())), spec));
			}else {
				sounds.add(applyOptions(sound(new ResourceLocation(targetSoundFile.getNamespace(), targetSoundFile.getPath() + i)), spec));
			}
		}
		SoundDefinition def = definition().with(sounds.toArray(new Sound[0]));
		if(spec.subtitleKey != null) {
			def.subtitle(spec.subtitleKey);
		} else if(spec.subtitleText != null) {
			String key = "subtitles." + superModId + "." + eventPath;
			def.subtitle(key);
			DataGenValueHolder.soundEventHolder.put(key, spec.subtitleText);
		}

		add(soundObj, def);
	}
	
	private Sound applyOptions(Sound s, SoundSpec spec) {
		if (spec.volume != null) s.volume(spec.volume);
		if (spec.pitch != null) s.pitch(spec.pitch);
		if (spec.attenuationDistance != null) s.attenuationDistance(spec.attenuationDistance);
		return s;
	}

	private SoundSpec spec() {
		return new SoundSpec(this.superModId);
	}

	private static final class SoundSpec {
		private String baseNamespace;
		private ResourceLocation soundPath;
		private int variants = 1;
		private Float volume;
		private Float pitch;
		private Integer attenuationDistance;
		private String subtitleText;
		private String subtitleKey;
		private boolean vanillaHandeling = false;

		public SoundSpec(String path) {
			this.baseNamespace = path;
		}

		public SoundSpec path(String location) {
			this.soundPath = new ResourceLocation(baseNamespace, location);
			return this;
		}

		public SoundSpec path(ResourceLocation location) {
			this.soundPath = location;
			return this;
		}

		public SoundSpec variants(int count) {
			this.variants = count;
			return this;
		}

		public SoundSpec volume(float vol) {
			this.volume = vol;
			return this;
		}

		public SoundSpec pitch(float p) {
			this.pitch = p;
			return this;
		}

		public SoundSpec attenuationDistance(int dist) {
			this.attenuationDistance = dist;
			return this;
		}

		public SoundSpec subtitle(String subtitleText) {
			this.subtitleText = subtitleText;
			this.subtitleKey = null;
			return this;
		}

		public SoundSpec subtitleKey(String subtitleKey) {
			this.subtitleKey = subtitleKey;
			this.subtitleText = null;
			return this;
		}

		public SoundSpec setVanillaHandeling() {
			this.vanillaHandeling = true;
			return this;
		}
	}

	@Override
	public String getName() {
		return "Renewed Extended Sound Definitions Provider";
	}
}
