package com.github.maximuslotro.lotrrextended.common.datagen.entity;

import java.util.function.Consumer;

import com.github.maximuslotro.lotrrextended.common.spawners.ExtendedSpawners;
import com.github.maximuslotro.lotrrextended.common.spawners.ExtendedStructureEntitySpawner;
import com.github.maximuslotro.lotrrextended.common.spawners.types.MultiSpawnType;

import lotr.common.init.ExtendedEntities;
import lotr.common.init.LOTREntities;
import net.minecraft.data.DataGenerator;
import net.minecraft.entity.EntityType;

public class ExtendedStructureSpawnerGenerator extends ExtendedStructureSpawnersProvider{

	public ExtendedStructureSpawnerGenerator(DataGenerator pDataGenerator, String pModId) {
		super(pDataGenerator, pModId);
	}

	@Override
	public void makeStructureSpawnPools(Consumer<ExtendedStructureEntitySpawner> pConsumer) {
		// old
		single(ExtendedEntities.DUCK.get()).setHomeInfo(false, 5).save(pConsumer, ExtendedSpawners.DUCK_SINGLE_old);
		single(EntityType.HORSE).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.HORSE_SINGLE_old);
		// ANIMALS
		single(EntityType.RABBIT).save(pConsumer, ExtendedSpawners.RABBIT_SINGLE);
		single(ExtendedEntities.HEDGEHOG.get()).save(pConsumer, ExtendedSpawners.HEDGEHOG_SINGLE);
		single(EntityType.BEE).save(pConsumer, ExtendedSpawners.BEE_SINGLE);
		single(EntityType.CHICKEN).save(pConsumer, ExtendedSpawners.CHICKEN_SINGLE);
		single(ExtendedEntities.DUCK.get()).setHomeInfo(false, 5).save(pConsumer, ExtendedSpawners.DUCK_SINGLE);
		single(EntityType.PARROT).save(pConsumer, ExtendedSpawners.PARROT_SINGLE);
		single(EntityType.SHEEP).save(pConsumer, ExtendedSpawners.SHEEP_SINGLE);
		single(EntityType.PIG).save(pConsumer, ExtendedSpawners.PIG_SINGLE);
		single(ExtendedEntities.HORSE_BOAR.get()).save(pConsumer, ExtendedSpawners.BOAR_SINGLE);
		single(EntityType.CAT).save(pConsumer, ExtendedSpawners.CAT_SINGLE);
		single(EntityType.COW).save(pConsumer, ExtendedSpawners.COW_SINGLE);
		single(EntityType.FOX).save(pConsumer, ExtendedSpawners.FOX_SINGLE);
		single(LOTREntities.CARACAL.get()).save(pConsumer, ExtendedSpawners.CARACAL_SINGLE);
		single(EntityType.HORSE).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.HORSE_SINGLE);
		single(EntityType.HORSE).setSpawnOffset2x2().setRandomDiscardChance(50).save(pConsumer, ExtendedSpawners.HORSE_SINGLE_DISCARD);
		single(EntityType.DONKEY).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.DONKEY_SINGLE);
		single(EntityType.MULE).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.MULE_SINGLE);
		singleWeighted(EntityType.MULE, 1, 1, 1).addSinglePool(EntityType.DONKEY, 2, 1, 1).addSinglePool(EntityType.HORSE, 5, 1, 1)
		.setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.EQUINE_SINGLE);
		single(EntityType.POLAR_BEAR).save(pConsumer, ExtendedSpawners.POLAR_BEAR_SINGLE);

		// HOBBITS
		single(ExtendedEntities.HOBBIT_FARMER.get()).setRespawnOnDeath().setHomeInfo(false, 16).save(pConsumer, ExtendedSpawners.HOBBIT_BARN_FARMER);
		single(ExtendedEntities.HOBBIT_FARMHAND.get()).setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.HOBBIT_BARN_FARMHAND);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 70, 1, 5).addSinglePool(EntityType.HORSE, 50, 1, 2).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.HOBBIT_BARN_ANIMALS);
		// un-disable when windmill hobbit is added
		single(LOTREntities.HOBBIT.get()).setRespawnOnDeath().setHomeInfo(false, 8).disableForFutureSpawning().save(pConsumer, ExtendedSpawners.HOBBIT_WINDMILL);
		couple(LOTREntities.HOBBIT.get(), 8).save(pConsumer, ExtendedSpawners.HOBBIT_FAMILY_HOLE_SMALL);
		couple(LOTREntities.HOBBIT.get(), 30).save(pConsumer, ExtendedSpawners.HOBBIT_FAMILY_HOLE_LARGE);
		couple(LOTREntities.HOBBIT.get(), 12).save(pConsumer, ExtendedSpawners.HOBBIT_FAMILY_HOUSE);
		single(ExtendedEntities.HOBBIT_BARTENDER.get()).setRespawnOnDeath().setHomeInfo(false, 16).save(pConsumer, ExtendedSpawners.HOBBIT_BARTENDER_SMALL);
		single(ExtendedEntities.HOBBIT_BARTENDER.get()).setRespawnOnDeath().setHomeInfo(false, 32).save(pConsumer, ExtendedSpawners.HOBBIT_BARTENDER_LARGE);
		persisted(LOTREntities.HOBBIT.get(), 2, 4, false, 10, 8).setBoundaries(4, -4, 12, 6, -2, 8).save(pConsumer, ExtendedSpawners.HOBBIT_PICNIC_TABLE);
		persisted(LOTREntities.HOBBIT.get(), 1, 3, false, 10, 8).setBoundaries(8, -8, 12, 6, -3, 8).save(pConsumer, ExtendedSpawners.HOBBIT_PICNIC_BLANKET);
		persisted(LOTREntities.HOBBIT.get(), 2, 5, false, 15, 8).setBoundaries(10, -8, 15, 6, -2, 8).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.HOBBIT_TAVERN_SMALL);
		persisted(LOTREntities.HOBBIT.get(), 4, 7, false, 18, 15).setBoundaries(12, -9, 20, 4, -4, 12).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.HOBBIT_TAVERN_LARGE);
		// un-disable when sheriff hobbit is added
		single(LOTREntities.HOBBIT.get(), 1, 1, false, 12, 1).setBoundaries(12, -9, 20, 1, -1, 2).disableForFutureSpawning().enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.HOBBIT_TAVERN_LARGE_SHERIFF);
		single(LOTREntities.HOBBIT.get()).disableForFutureSpawning().setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.HOBBIT_BILBO);
		// RANGERS
		single(ExtendedEntities.DUNEDAIN_RANGER.get()).setHomeInfo(false, 3).setRandomDiscardChance(60).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_SINGLE_CHANCE);
		persisted(ExtendedEntities.DUNEDAIN_RANGER.get(), 1, 4, false, 16, 4).setBoundaries(20, -12, 20, 4, -4, 8).enableSpawningAtSpawner(60).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_WATCHTOWER);
		persisted(ExtendedEntities.DUNEDAIN_RANGER.get(), 1, 4, false, 18, 5).setBoundaries(12, -12, 24, 4, -4, 8).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_CAMP);
		persisted(ExtendedEntities.DUNEDAIN_RANGER.get(), 1, 3, false, 12, 4).setBoundaries(12, -12, 16, 4, -4, 8).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_ENCAMPMENT);
		single(ExtendedEntities.DUNEDAIN_RANGER_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 10).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_ENCAMPMENT_CAPTAIN);
		persisted(ExtendedEntities.DUNEDAIN_RANGER.get(), 1, 1, false, 18, 2).setBoundaries(12, -12, 10, 4, -4, 6).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_HOUSE_CAMP);
		single(ExtendedEntities.DUNEDAIN_RANGER_CAPTAIN.get()).setHomeInfo(false, 10).setRandomDiscardChance(80).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_CAMP_CAPTAIN);
		single(ExtendedEntities.DUNEDAIN_RANGER_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 10).save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_CAMP_CAPTAIN_PERMANENT);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 90, 1, 5).addSinglePool(EntityType.HORSE, 100, 1, 2).setPoolRolls(3).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.DUNEDAIN_RANGER_CAMP_ANIMALS);
		//Gundabad
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.GUNDABAD_ORC.get(), 100).addPool(LOTREntities.GUNDABAD_ORC_ARCHER.get(), 80)
			.build(), 1, 4, false, 18, 5).setBoundaries(12, -12, 24, 4, -4, 8).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.GUNDABAD_CAMP_ORC);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.GUNDABAD_ORC.get(), 100).addPool(LOTREntities.GUNDABAD_ORC_ARCHER.get(), 80)
			.build(), 1, 4, false, 10, 4).enableSpawningAtSpawner().setEntitySpawnRateMinutes(20).save(pConsumer, ExtendedSpawners.GUNDABAD_ORC_RUIN);
		single(ExtendedEntities.GUNDABAD_ORC_CHIEFTAIN.get()).setHomeInfo(false, 10).setRandomDiscardChance(80).save(pConsumer, ExtendedSpawners.GUNDABAD_CAMP_CAPTAIN);
		single(ExtendedEntities.GUNDABAD_ORC_CHIEFTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 10).save(pConsumer, ExtendedSpawners.GUNDABAD_CAMP_CAPTAIN_PERMANENT);
		single(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.HOBBIT.get(), 80).addPool(LOTREntities.BREE_HOBBIT.get(), 80)
			.addPool(LOTREntities.BREE_MAN.get(), 90).addPool(ExtendedEntities.DUNEDAIN_RANGER.get(), 50)
			.addPool(LOTREntities.BLUE_MOUNTAINS_DWARF.get(), 30).addPool(LOTREntities.LINDON_ELF.get(), 1)
			.addPool(LOTREntities.RIVENDELL_ELF.get(), 1).addPool(LOTREntities.GUNDABAD_ORC.get(), 5)
			.addPool(LOTREntities.GUNDABAD_ORC_ARCHER.get(), 5).build()).setRandomDiscardChance(40).save(pConsumer, ExtendedSpawners.GUNDABAD_CAMP_PRISONERS);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.GUNDABAD_ORC.get(), 100).addPool(LOTREntities.GUNDABAD_ORC_ARCHER.get(), 80)
			.build(), 5, 7, false, 26, 20).setBoundaries(12, -12, 24, 4, -4, 20).enableSpawningAtSpawner(70).save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_ORC);
		single(ExtendedEntities.GUNDABAD_ORC_CHIEFTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_CAPTAIN);
		single(ExtendedEntities.GUNDABAD_CAMP_TRADER.get()).setRespawnOnDeath().setHomeInfo(false, 5).save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_TRADER);
		single(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.HOBBIT.get(), 80).addPool(LOTREntities.BREE_HOBBIT.get(), 80)
			.addPool(LOTREntities.BREE_MAN.get(), 90).addPool(ExtendedEntities.DUNEDAIN_RANGER.get(), 50)
			.addPool(LOTREntities.BLUE_MOUNTAINS_DWARF.get(), 30).addPool(LOTREntities.LINDON_ELF.get(), 1)
			.addPool(LOTREntities.RIVENDELL_ELF.get(), 1).addPool(LOTREntities.GUNDABAD_ORC.get(), 5)
			.addPool(LOTREntities.GUNDABAD_ORC_ARCHER.get(), 5).build()).setRandomDiscardChance(30).save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_PRISONERS);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 90, 1, 5).setPoolRolls(2).save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_ANIMAL);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.GUNDABAD_WARG.get(), 100).build(), 2, 3, true, 26, 8)
		.setBoundaries(12, -12, 24, 4, -4, 20).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.GUNDABAD_ENCAMPMENT_WARG);
		// Bree Hamlets
		couple(LOTREntities.BREE_MAN.get(), 10).save(pConsumer, ExtendedSpawners.BREE_HAMLET_FAMILY);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 70, 1, 5).addSinglePool(EntityType.HORSE, 50, 1, 2).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.BREE_HAMLET_ANIMALS);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BREE_GUARD.get(), 10).addPool(LOTREntities.BREE_MAN.get(), 100)
			.build(), 1, 4, false, 25, 5).setBoundaries(12, -12, 24, 8, -4, 14).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.BREE_HAMLET_AREA);
		single(ExtendedEntities.BREE_SHERIFF.get()).setRespawnOnDeath().setHomeInfo(false, 12).setRandomDiscardChance(20).save(pConsumer, ExtendedSpawners.BREE_HAMLET_GUARD_HOUSE_SHERIFF);
		single(ExtendedEntities.BREE_POTTER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_HAMLET_POTTER);
		single(ExtendedEntities.BREE_FARMER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_HAMLET_FARMER);
		persisted(LOTREntities.BREE_GUARD.get(), 1, 4, false, 24, 5).setBoundaries(12, -12, 32, 4, -4, 16).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.BREE_HAMLET_GUARD_HOUSE);
		single(LOTREntities.BREE_MAN.get()).setRespawnOnDeath().setHomeInfo(false, 8).disableForFutureSpawning().save(pConsumer, ExtendedSpawners.BREE_HAMLET_MILLER);
		// Bree Villages
		couple(LOTREntities.BREE_MAN.get(), 10).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_FAMILY_SPAWNER);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 70, 1, 5).addSinglePool(EntityType.HORSE, 50, 1, 2).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.BREE_VILLAGE_ANIMALS);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BREE_GUARD.get(), 20).addPool(LOTREntities.BREE_MAN.get(), 100).addPool(LOTREntities.BREE_HOBBIT.get(), 20)
			.build(), 1, 4, false, 25, 5).setBoundaries(12, -12, 32, 8, -4, 18).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_AREA_SPAWNER);
		single(ExtendedEntities.BREE_SHERIFF.get()).setRespawnOnDeath().setHomeInfo(false, 12).setRandomDiscardChance(20).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_GUARD_HOUSE_SHERIFF);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_POTTER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_POTTER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_POTTER);
		single(ExtendedEntities.BREE_FARMER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_FARMER);
		persisted(LOTREntities.BREE_GUARD.get(), 1, 4, false, 24, 5).setBoundaries(12, -12, 32, 4, -4, 16).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_GUARD_HOUSE);
		single(ExtendedEntities.BREE_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_SMITH);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_BAKER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BAKER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_BAKER);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_BUTCHER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BUTCHER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_BUTCHER);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_BREWER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BREWER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_BREWER);
		single(ExtendedEntities.BREE_STONEMASON.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_STONEMASON);
		single(ExtendedEntities.BREE_LUMBERMAN.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_LUMBERMAN);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_INNKEEPER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_INNKEEPER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_INNKEEPER);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_FLORIST.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_FLORIST.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_FLORIST);
		single(ExtendedEntities.BREE_CHEESEMONGER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_CHEESEMONGER);
		single(ExtendedEntities.BREE_LEATHERWORKER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_LEATHERWORKER);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.BREE_BAKER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BAKER.get(), 1)
			.addPool(ExtendedEntities.BREE_BREWER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BREWER.get(), 1)
			.addPool(ExtendedEntities.BREE_BUTCHER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_BUTCHER.get(), 1)
			.addPool(ExtendedEntities.BREE_FLORIST.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_FLORIST.get(), 1)
			.addPool(ExtendedEntities.BREE_LEATHERWORKER.get(), 1)
			.addPool(ExtendedEntities.BREE_STONEMASON.get(), 1)
			.addPool(ExtendedEntities.BREE_LUMBERMAN.get(), 1)
			.addPool(ExtendedEntities.BREE_SMITH.get(), 1)
			.addPool(ExtendedEntities.BREE_FARMER.get(), 1)
			.addPool(ExtendedEntities.BREE_POTTER.get(), 1).addPool(ExtendedEntities.BREE_HOBBIT_POTTER.get(), 1)
			.build()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_STALL);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BREE_MAN.get(), 1).addPool(LOTREntities.BREE_HOBBIT.get(), 1)
			.build(), 2, 5, false, 15, 8).setBoundaries(10, -8, 15, 10, -2, 8).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.BREE_VILLAGE_INN);
		single(ExtendedEntities.BREE_STABLEMASTER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_STABLEMASTER);
		single(LOTREntities.BREE_MAN.get()).setRespawnOnDeath().disableForFutureSpawning().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_MANOR_LORD);
		single(ExtendedEntities.BREE_SHERIFF.get()).setRespawnOnDeath().setHomeInfo(false, 6).setRandomDiscardChance(50).save(pConsumer, ExtendedSpawners.BREE_VILLAGE_MANOR_SHERIFF);
		// BLUE MOUNTAINS
		single(ExtendedEntities.BLUE_DWARVEN_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_SMITH);
		single(ExtendedEntities.BLUE_DWARVEN_COMMANDER.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_COMMANDER);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BLUE_MOUNTAINS_WARRIOR.get(), 2).addPool(LOTREntities.BLUE_MOUNTAINS_ARCHER.get(), 1)
			.build(), 2, 5, false, 15, 8).setBoundaries(10, -8, 15, 4, -2, 5).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_STRONGHOLD);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BLUE_MOUNTAINS_WARRIOR.get(), 2).addPool(LOTREntities.BLUE_MOUNTAINS_ARCHER.get(), 1)
			.build(), 2, 5, false, 30, 8).setBoundaries(10, -8, 15, 4, -2, 5).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_STRONGHOLD_ALT);
		single(ExtendedEntities.BLUE_DWARVEN_BARTENDER.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_BARTENDER);
		couple(LOTREntities.BLUE_MOUNTAINS_DWARF.get(), 12).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_FAMILY);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.BLUE_MOUNTAINS_DWARF.get(), 1)
			.build(), 5, 7, false, 26, 20).setBoundaries(12, -12, 24, 4, -4, 16).enableSpawningAtSpawner(30).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_AREA);
		single(ExtendedEntities.BLUE_DWARVEN_STONEMASON.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_STONEMASON);
		single(ExtendedEntities.BLUE_DWARVEN_BUTCHER.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.BLUE_MOUNTIAN_BUTCHER);
		persistedSingle(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.RIVENDELL_WANDERER.get(), 5)
			.addPool(ExtendedEntities.GALADHRIM_WANDERER.get(), 1)
			.build(), false, 5).setPersistenceRequired(false).setEntitySpawnRateMinutes(15).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.BLUE_MOUNTAINS_TEMP_ELF_TRADER);
		persistedSingle(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.ODDMENT_COLLECTOR.get(), 5)
			.addPool(ExtendedEntities.BREE_MERCHANT.get(), 1)
			.build(), false, 5).setPersistenceRequired(false).setEntitySpawnRateMinutes(15).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.BLUE_MOUNTAINS_TEMP_MAN_TRADER);
		// DWARVEN
		single(ExtendedEntities.DWARVEN_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.DWARVEN_SMITH);
		single(ExtendedEntities.DWARVEN_COMMANDER.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.DWARVEN_COMMANDER);
		// RIVENDELL
		single(LOTREntities.RIVENDELL_ELF.get(), 1, 2, 0).setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.RIVENDELL_HOUSE);
		single(ExtendedEntities.RIVENDELL_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.RIVENDELL_SMITH);
		single(ExtendedEntities.RIVENDELL_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.RIVENDELL_CAPTAIN);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.RIVENDELL_ELF.get(), 1).addPool(LOTREntities.RIVENDELL_WARRIOR.get(), 1)
			.build(), 2, 5, false, 15, 8).setBoundaries(10, -8, 15, 10, -2, 8).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.RIVENDELL_AREA);
		persisted(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.IMLADRIS_GUARD.get(), 7).addPool(LOTREntities.RIVENDELL_WARRIOR.get(), 1)
			.build(), 2, 5, false, 15, 8).setBoundaries(20, -10, 32, 10, -2, 8).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.RIVENDELL_GUARD);
		single(ExtendedEntities.ELROND.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.RIVENDELL_ELROND);
		single(ExtendedEntities.RIVENDELL_WEAVER.get()).setRespawnOnDeath().setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.RIVENDELL_WEAVER);
		// LINDON
		single(LOTREntities.LINDON_ELF.get(), 1, 2, 0).setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.LINDON_HOUSE);
		single(ExtendedEntities.LINDON_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.LINDON_SMITH);
		single(ExtendedEntities.LINDON_LORD.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.LINDON_CAPTAIN);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.LINDON_ELF.get(), 1).addPool(LOTREntities.LINDON_WARRIOR.get(), 1)
			.build(), 2, 5, false, 15, 8).setBoundaries(10, -8, 15, 10, -2, 8).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.LINDON_AREA);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.LINDON_WARRIOR.get(), 1)
			.build(), 2, 5, true, 15, 8).setBoundaries(70, -8, 15, 60, -3, 4).save(pConsumer, ExtendedSpawners.LINDON_TOWER_HILLS_TOWER);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.LINDON_ELF.get(), 1).addPool(LOTREntities.LINDON_WARRIOR.get(), 1)
			.build(), 1, 3, true, 15, 6).setBoundaries(40, -8, 8, 32, -4, 2).save(pConsumer, ExtendedSpawners.LINDON_TOWER_HILLS);
		single(ExtendedEntities.LINDON_WEAVER.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.LINDON_WEAVER);
		single(MultiSpawnType.Builder.multi()
			.addPool(ExtendedEntities.LINDON_WEAVER.get(), 2).addPool(ExtendedEntities.LINDON_SMITH.get(), 1)
			.addPool(ExtendedEntities.LINDON_FLORIST.get(), 2)
			.build()).setRespawnOnDeath().setRandomDiscardChance(40).setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.LINDON_MARKET);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.LINDON_ELF.get(), 1).addPool(LOTREntities.LINDON_WARRIOR.get(), 4)
			.build(), 1, 4, false, 15, 15).setBoundaries(10, -10, 15, 0, 0, 0).enableSpawningAtSpawner().save(pConsumer, ExtendedSpawners.LINDON_CASTLE);
		// ISENGARD
		single(ExtendedEntities.URUK_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 6).save(pConsumer, ExtendedSpawners.ISENGARD_SMITH);
		single(ExtendedEntities.URUK_SUPPLIER.get()).setRespawnOnDeath().setHomeInfo(false, 6).save(pConsumer, ExtendedSpawners.ISENGARD_SUPPLIER);
		single(ExtendedEntities.URUK_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.ISENGARD_CAPTAIN);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.ISENGARD_SNAGA.get(), 5).addPool(LOTREntities.ISENGARD_SNAGA_ARCHER.get(), 5)
			.addPool(LOTREntities.URUK.get(), 5).addPool(LOTREntities.URUK_ARCHER.get(), 3)
			.addPool(LOTREntities.ISENGARD_WARG.get(), 3).addPool(ExtendedEntities.URUK_BERSERKER.get(), 1)
			.build(), 2, 6, false, 30, 15).setBoundaries(15, -8, 30, 10, -2, 12).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.ISENGARD_AREA);
		single(ExtendedEntities.URUK_SMITH.get()).setRespawnOnDeath().disableForFutureSpawning().setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.SARUMAN);
		single(MultiSpawnType.Builder.multi()
			.addPool(LOTREntities.HOBBIT.get(), 10).addPool(LOTREntities.BREE_HOBBIT.get(), 10)
			.addPool(LOTREntities.BREE_MAN.get(), 20).addPool(ExtendedEntities.DUNEDAIN_RANGER.get(), 40)
			.addPool(LOTREntities.BLUE_MOUNTAINS_DWARF.get(), 10).addPool(LOTREntities.LINDON_ELF.get(), 10)
			.addPool(LOTREntities.RIVENDELL_ELF.get(), 20).addPool(LOTREntities.ROHAN_MAN.get(), 80)
			.addPool(LOTREntities.GONDOR_MAN.get(), 60).build()).setRandomDiscardChance(30).save(pConsumer, ExtendedSpawners.ISENGARD_PRISONER);
		persisted(LOTREntities.URUK_ARCHER.get(), 1, 4, false, 8, 4).setBoundaries(10, -10, 10, 2, -2, 4).enableSpawningAtSpawner(60).save(pConsumer, ExtendedSpawners.ISENGARD_ARCHER);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.ISENGARD_WARG.get(), 100).build(), 2, 3, false, 26, 8)
		.setBoundaries(12, -8, 16, 4, -4, 6).enableSpawningAtSpawner(50).save(pConsumer, ExtendedSpawners.ISENGARD_WARG_PIT);
		// DUNLENDING
		single(ExtendedEntities.DUNLENDING_WARLORD.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.DUNLENDING_WARLORD);
		single(ExtendedEntities.DUNLENDING_BARTENDER.get()).setRespawnOnDeath().setHomeInfo(false, 6).save(pConsumer, ExtendedSpawners.DUNLENDING_BARTENDER);
		single(ExtendedEntities.DUNLENDING_SMITH.get()).setRespawnOnDeath().setHomeInfo(false, 6).save(pConsumer, ExtendedSpawners.DUNLENDING_SMITH);
		single(LOTREntities.DUNLENDING.get()).setHomeInfo(false, 8).save(pConsumer, ExtendedSpawners.DUNLENDING_HOUSE);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.DUNLENDING_WARRIOR.get(), 10).addPool(LOTREntities.DUNLENDING_WARRIOR.get(), 3).addPool(LOTREntities.DUNLENDING_BOWMAN.get(), 1)
			.build(), 2, 6, false, 16, 8).setBoundaries(15, -8, 12, 6, -1, 4).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.DUNLENDING_AREA);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.DUNLENDING_WARRIOR.get(), 10).addPool(LOTREntities.DUNLENDING_BOWMAN.get(), 5)
			.addPool(ExtendedEntities.DUNLENDING_AXE_THROWER.get(), 3).addPool(ExtendedEntities.DUNLENDING_BERSERKER.get(), 1)
			.build(), 2, 6, false, 16, 8).setBoundaries(15, -8, 12, 6, -1, 3).enableSpawningAtSpawner(20).save(pConsumer, ExtendedSpawners.DUNLENDING_WARRIOR_AREA);
		persisted(MultiSpawnType.Builder.multi().addPool(LOTREntities.DUNLENDING_WARRIOR.get(), 10).addPool(LOTREntities.DUNLENDING_WARRIOR.get(), 1).addPool(LOTREntities.DUNLENDING_BOWMAN.get(), 1)
			.build(), 2, 6, false, 16, 8).setBoundaries(10, -8, 12, 1, -1, 3).enableSpawningAtSpawner(50).save(pConsumer, ExtendedSpawners.DUNLENDING_TAVERN_AREA);
		single(ExtendedEntities.DUNLENDING_FARMER.get()).setRespawnOnDeath().setHomeInfo(false, 6).save(pConsumer, ExtendedSpawners.DUNLENDING_FARMER);
		single(ExtendedEntities.DUNLENDING_FARMHAND.get()).setHomeInfo(false, 12).save(pConsumer, ExtendedSpawners.DUNLENDING_FARMHAND);
		singleWeighted(EntityType.COW, 90, 1, 3).addSinglePool(EntityType.SHEEP, 90, 1, 3).addSinglePool(EntityType.PIG, 90, 1, 3)
		.addSinglePool(EntityType.CHICKEN, 70, 1, 5).addSinglePool(EntityType.HORSE, 50, 1, 2).setSpawnOffset2x2().save(pConsumer, ExtendedSpawners.DUNLENDING_FARMER_ANIMALS);
		// ROHAN
		single(ExtendedEntities.ROHIRRIM_MARSHAL.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.ROHAN_MARSHAL);
		// UMBAR
		single(ExtendedEntities.UMBAR_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.UMBAR_CAPTAIN);
		// MORDOR
		single(ExtendedEntities.MORDOR_ORC_COMMANDER.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.MORDOR_COMMANDER);
		// GONDOR
		single(ExtendedEntities.GONDOR_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.GONDORIAN_CAPTAIN);
		// COAST SOUTHRON
		single(ExtendedEntities.COAST_SOUTHRON_WARLORD.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.COAST_SOUTHRON_WARLORD);
		// HARNENNOR
		single(ExtendedEntities.HARNENNOR_WARLORD.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.HARNENNOR_WARLORD);
		// DALISH
		single(ExtendedEntities.DALE_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.DALISH_CAPTAIN);
		// GALADHRIM
		single(ExtendedEntities.GALADHRIM_LORD.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.GALADHRIM_LORD);
		// WOODLAND REALM
		single(ExtendedEntities.WOOD_ELF_CAPTAIN.get()).setRespawnOnDeath().setHomeInfo(false, 4).save(pConsumer, ExtendedSpawners.WOOD_ELF_CAPTAIN);
	}
}