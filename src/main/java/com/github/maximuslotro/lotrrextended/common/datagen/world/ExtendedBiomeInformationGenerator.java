package com.github.maximuslotro.lotrrextended.common.datagen.world;

import java.util.function.Consumer;

import com.github.maximuslotro.lotrrextended.common.enums.ExtendedBanditChance;
import com.github.maximuslotro.lotrrextended.common.enums.ExtendedInvasionChance;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedBiomePointers;
import com.github.maximuslotro.lotrrextended.common.world.biome.ExtendedBiomeInformation;

import lotr.common.init.ExtendedEntities;
import lotr.common.world.ExtendedInvasions;
import net.minecraft.data.DataGenerator;

public class ExtendedBiomeInformationGenerator extends ExtendedBiomeInformationProvider{

	public ExtendedBiomeInformationGenerator(DataGenerator pDataGenerator, String pModId) {
		super(pDataGenerator, pModId);
	}
	// Unported Biomes & Conquest Gain Rates:
	// - dorEnErnilHills: 0.5
	// - lindonCoast: 0.5
	// - pelennor: 0.2
	// - erebor: 0.2
	// - woodlandRealmHills: 0.2
	// - nanUngol: 0.5
	// - tauredainClearing: 0.5
	// - dolGuldur: 0.2
	// - udun: 0.5
	// - rhunLand: 0.75
	// - rhunRedForest: 0.5
	@Override
	public void makeBiomeInformation(Consumer<ExtendedBiomeInformation> pConsumer) {
		// Generic
		make(ExtendedBiomePointers.RIVER).save(pConsumer);
		make(ExtendedBiomePointers.SEA).save(pConsumer);
		make(ExtendedBiomePointers.ISLAND).save(pConsumer);
		make(ExtendedBiomePointers.WESTERN_ISLES).save(pConsumer);
		make(ExtendedBiomePointers.BEACH).save(pConsumer);
		make(ExtendedBiomePointers.WHITE_BEACH).save(pConsumer);
		make(ExtendedBiomePointers.LAKE).save(pConsumer);
		// Shire
		ExtendedBiomeInformation shire = make(ExtendedBiomePointers.SHIRE).setConquestRate(0.2f)
				// TODO add iron hills and dalish merchants
				.addTrader(ExtendedEntities.BREE_MERCHANT.get(), 40)
				.addTrader(ExtendedEntities.BREE_MERCHANT.get(), 30)
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 20)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 5)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 5).save(pConsumer);
		make(ExtendedBiomePointers.SHIRE_WOODLANDS).parent(shire).save(pConsumer);
		make(ExtendedBiomePointers.SHIRE_MOORS).parent(shire).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.WHITE_DOWNS).parent(shire).save(pConsumer);
		make(ExtendedBiomePointers.SHIRE_MARSHES).parent(shire).save(pConsumer);
		make(ExtendedBiomePointers.OLD_FOREST).setConquestRate(0).save(pConsumer);
		// Bree
		ExtendedBiomeInformation bree = make(ExtendedBiomePointers.BREELAND).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE)
				// TODO add iron hills and dalish merchants
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 7)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 8)
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 45)
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 40).save(pConsumer);
		make(ExtendedBiomePointers.CHETWOOD).parent(bree).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addTrader(ExtendedEntities.BREE_MERCHANT.get(), 35)
		.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 12)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 20).save(pConsumer);
		// Barrow downs
		ExtendedBiomeInformation barrowDowns = make(ExtendedBiomePointers.BARROW_DOWNS).setConquestRate(0.2f).save(pConsumer);
		make(ExtendedBiomePointers.BARROW_DOWNS_RIVER).parent(barrowDowns).save(pConsumer);
		// Rivendell
		ExtendedBiomeInformation rivendell = make(ExtendedBiomePointers.RIVENDELL).setConquestRate(0.2f)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 100).save(pConsumer);
		make(ExtendedBiomePointers.RIVENDELL_CLIFFS).parent(rivendell).clearTraders().save(pConsumer);
		make(ExtendedBiomePointers.RIVENDELL_RIVER).parent(rivendell).clearTraders().clearInvasions().save(pConsumer);
		make(ExtendedBiomePointers.RIVENDELL_VALLEY).parent(rivendell).save(pConsumer);
		make(ExtendedBiomePointers.RIVENDELL_HILLS).parent(rivendell)
		.addInvasion(ExtendedInvasions.RIVENDELL, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE).save(pConsumer);
		// Lindon
		ExtendedBiomeInformation lindon = make(ExtendedBiomePointers.LINDON).setConquestRate(0.5f)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 40)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 35)
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 25).save(pConsumer);
		make(ExtendedBiomePointers.LINDON_WOODLANDS).parent(lindon).save(pConsumer);
		// Blue Mountains
		ExtendedBiomeInformation blueMountains = make(ExtendedBiomePointers.BLUE_MOUNTAINS).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
				//TODO add iron hills and dalish merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 75)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 25).save(pConsumer);
		make(ExtendedBiomePointers.BLUE_MOUNTAINS_FOOTHILLS).parent(blueMountains).save(pConsumer);
		// Lone Lands
		ExtendedBiomeInformation loneLands = make(ExtendedBiomePointers.LONE_LANDS).setBanditChance(ExtendedBanditChance.COMMON)
				.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.COMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.COMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.COMMON)
				.addInvasion(ExtendedInvasions.RIVENDELL, ExtendedInvasionChance.RARE)
				//TODO add iron hills merchant
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 30)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 8)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 8)
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 24)
				.addTrader(ExtendedEntities.BREE_MERCHANT.get(), 30).save(pConsumer);
		make(ExtendedBiomePointers.LONE_LANDS_HILLS).parent(loneLands).save(pConsumer);
		// Eriador
		ExtendedBiomeInformation eriador = make(ExtendedBiomePointers.ERIADOR).setBanditChance(ExtendedBanditChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
				//TODO add iron hills merchant
				.addTrader(ExtendedEntities.BREE_MERCHANT.get(), 35)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 5)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 5)
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 30)
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 25).save(pConsumer);
		make(ExtendedBiomePointers.ERIADOR_DOWNS).parent(eriador).save(pConsumer);
		make(ExtendedBiomePointers.HILLS_OF_EVENDIM).parent(eriador).save(pConsumer);
		make(ExtendedBiomePointers.EREGION).setBanditChance(ExtendedBanditChance.RARE)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON).clearTraders()
		//TODO add iron hills merchant
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 20)
		.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 20)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 30)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.ETTENMOORS).setConquestRate(0.75f).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.COMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.COMMON).save(pConsumer);
		make(ExtendedBiomePointers.TROLLSHAWS).setBanditChance(ExtendedBanditChance.COMMON)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.COLDFELLS).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.MIDGEWATER).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.SWANFLEET).setBanditChance(ExtendedBanditChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.TOWER_HILLS).setConquestRate(0.5f).setBanditChance(ExtendedBanditChance.RARE)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 35)
		.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 40)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 35)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 25).save(pConsumer);
		make(ExtendedBiomePointers.MINHIRIATH).parent(eriador).clearTraders()
		//TODO add iron hills merchant
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 20)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 45)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.ERYN_VORN).parent(eriador).save(pConsumer);
		// Angmar
		ExtendedBiomeInformation angmar = make(ExtendedBiomePointers.ANGMAR).setConquestRate(0.5f)
				.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.LINDON, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.RIVENDELL, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.ANGMAR_MOUNTAINS).parent(angmar).save(pConsumer);
		// Dunland
		make(ExtendedBiomePointers.DUNLAND).setConquestRate(0.5f).setBanditChance(ExtendedBanditChance.COMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.ROHAN, ExtendedInvasionChance.UNCOMMON)
		//TODO add iron hills and dalish merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 50)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 50).save(pConsumer);
		make(ExtendedBiomePointers.DRUWAITH_IAUR).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.ENEDWAITH).setBanditChance(ExtendedBanditChance.COMMON)
		.addInvasion(ExtendedInvasions.DUNEDAIN, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.DUNLAND, ExtendedInvasionChance.UNCOMMON)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 50).save(pConsumer);
		make(ExtendedBiomePointers.ADORNLAND).setBanditChance(ExtendedBanditChance.COMMON)
		.addInvasion(ExtendedInvasions.DUNLAND, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.ISENGARD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.ROHAN, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE)
		//TODO add iron hills and dalish merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 50)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 25).save(pConsumer);
		// Isengard
		make(ExtendedBiomePointers.NAN_CURUNIR).setConquestRate(0.2f).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.ROHAN, ExtendedInvasionChance.RARE).save(pConsumer);
		// Rohan
		ExtendedBiomeInformation rohan = make(ExtendedBiomePointers.ROHAN).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.ISENGARD, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.DUNLAND, ExtendedInvasionChance.UNCOMMON)
				// TODO add iron hills, dalish and dorwinion(man) merchants
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 30)
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 70).save(pConsumer);
		make(ExtendedBiomePointers.WOLD).parent(rohan).setBanditChance(ExtendedBanditChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.URUK_HIGHLANDS).parent(rohan).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.clearInvasions().addInvasion(ExtendedInvasions.ROHAN, ExtendedInvasionChance.COMMON)
		// TODO add iron hills merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 50)
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 15).save(pConsumer);
		// Gondor
		ExtendedBiomeInformation gondor = make(ExtendedBiomePointers.ANORIEN).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE)
				// TODO add dalish, dorwinion, iron hills merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 65)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 35).save(pConsumer);
		make(ExtendedBiomePointers.ANFALAS).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.MOUTHS_OF_ENTWASH).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.FIELD_OF_CORMALLEN).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.ITHILIEN).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.COMMON)
		.addInvasion(ExtendedInvasions.GONDOR, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 50)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 50).save(pConsumer);
		make(ExtendedBiomePointers.ANDRAST).parent(gondor).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.clearTraders().clearInvasions().save(pConsumer);
		make(ExtendedBiomePointers.LOSSARNACH).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.LEBENNIN).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.ETHIR_ANDUIN).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.PELARGIR).parent(gondor).setConquestRate(0.2f).save(pConsumer);
		make(ExtendedBiomePointers.LAMEDON).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.LAMEDON_HILLS).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.BLACKROOT_VALE).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.PINNATH_GELIN).parent(gondor).save(pConsumer);
		make(ExtendedBiomePointers.FURTHER_GONDOR).parent(gondor).clearInvasions()
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.TOLFALAS).setBanditChance(ExtendedBanditChance.COMMON).save(pConsumer);
		ExtendedBiomeInformation dol_amroth = make(ExtendedBiomePointers.DOR_EN_ERNIL).setConquestRate(0.5f).setBanditChance(ExtendedBanditChance.RARE)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE)
		// TODO add dalish, dorwinion, merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 65)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 35).save(pConsumer);
		make(ExtendedBiomePointers.EMYN_EN_ERNIL).parent(dol_amroth).save(pConsumer);
		ExtendedBiomeInformation whiteMountains = make(ExtendedBiomePointers.WHITE_MOUNTAINS).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.WHITE_MOUNTAINS_FOOTHILLS).parent(whiteMountains).save(pConsumer);
		// Fangorn
		make(ExtendedBiomePointers.FANGORN).setConquestRate(0.2f)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 100).save(pConsumer);
		make(ExtendedBiomePointers.FANGORN_WASTELAND).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.ISENGARD, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.ROHAN, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		// Misty Mountains
		ExtendedBiomeInformation mistyMountains = make(ExtendedBiomePointers.MISTY_MOUNTAINS).save(pConsumer);
		make(ExtendedBiomePointers.MISTY_MOUNTAINS_FOOTHILLS).parent(mistyMountains).save(pConsumer);
		// Mordor
		make(ExtendedBiomePointers.MORDOR).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.MORDOR_RIVER).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.MORDOR_MOUNTAINS).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.BROWN_LANDS)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.NURNEN).save(pConsumer);
		make(ExtendedBiomePointers.NURN).save(pConsumer);
		make(ExtendedBiomePointers.NURN_RIVER).save(pConsumer);
		make(ExtendedBiomePointers.NURN_MARSHES).save(pConsumer);
		make(ExtendedBiomePointers.GORGOROTH).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.GORGOROTH_RIVER).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.DAGORLAD)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		ExtendedBiomeInformation morgulVale = make(ExtendedBiomePointers.MORGUL_VALE).setConquestRate(0.5f).save(pConsumer);
		make(ExtendedBiomePointers.MORGUL_VALE_RIVER).parent(morgulVale).save(pConsumer);
		// Lothlorien
		ExtendedBiomeInformation lothlorien = make(ExtendedBiomePointers.LOTHLORIEN).setConquestRate(0.2f)
				.addTrader(ExtendedEntities.RIVENDELL_WANDERER.get(), 100).save(pConsumer);
		make(ExtendedBiomePointers.LOTHLORIEN_EAVES).parent(lothlorien)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.RARE).save(pConsumer);
		// Mirkwood
		ExtendedBiomeInformation mirkwood = make(ExtendedBiomePointers.MIRKWOOD)
				.addInvasion(ExtendedInvasions.WOODLAND_REALM, ExtendedInvasionChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.NORTHERN_MIRKWOOD).parent(mirkwood)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.MIRKWOOD_MOUNTAINS).parent(mirkwood).save(pConsumer);
		// Dale
		ExtendedBiomeInformation dale = make(ExtendedBiomePointers.DALE).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE)
				//TODO add iron hills and dorwinion merchants
				.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 20)
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.NORTHERN_DALE).parent(dale).save(pConsumer);
		// Woodland realm
		make(ExtendedBiomePointers.WOODLAND_REALM).setConquestRate(0.2f)
		//TODO add dorwinion(elf) merchant
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 20).save(pConsumer);
		// Iron Hills
		make(ExtendedBiomePointers.IRON_HILLS).setBanditChance(ExtendedBanditChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
		//TODO add dalish and dorwinion(man) merchants
		.addTrader(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), 40)
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 60).save(pConsumer);
		// Fordwaith
		make(ExtendedBiomePointers.FORODWAITH).save(pConsumer);
		make(ExtendedBiomePointers.FORODWAITH_MOUNTAINS).save(pConsumer);
		make(ExtendedBiomePointers.FOROCHEL).save(pConsumer);
		// North-lands
		make(ExtendedBiomePointers.NORTHLANDS).setBanditChance(ExtendedBanditChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.NORTHLANDS_FOREST).setBanditChance(ExtendedBanditChance.UNCOMMON).save(pConsumer);
		make(ExtendedBiomePointers.DENSE_NORTHLANDS_FOREST).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.SNOWY_NORTHLANDS).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.SNOWY_NORTHLANDS_FOREST).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.DENSE_SNOWY_NORTHLANDS_FOREST).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		// Grey Mountains
		ExtendedBiomeInformation greyMountains = make(ExtendedBiomePointers.GREY_MOUNTAINS).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.DURINS_FOLK, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.GREY_MOUNTAINS_FOOTHILLS).parent(greyMountains).save(pConsumer);
		// Wilderland
		make(ExtendedBiomePointers.WILDERLAND).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON)
		//TODO add dorwinion, dalish, iron hills, and harad merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 40).save(pConsumer);
		make(ExtendedBiomePointers.NORTHERN_WILDERLAND).setBanditChance(ExtendedBanditChance.RARE)
		//TODO add dalish, iron hills, and harad merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 40).save(pConsumer);
		// Dorwinion
		ExtendedBiomeInformation dorwinion = make(ExtendedBiomePointers.DORWINION).setConquestRate(0.75f).setBanditChance(ExtendedBanditChance.RARE)
				.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE)
				//TODO add dalish, iron hills, and harad merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 40)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 40).save(pConsumer);
		make(ExtendedBiomePointers.EMYN_WINION).parent(dorwinion).save(pConsumer);
		// Anduin
		ExtendedBiomeInformation anduin = make(ExtendedBiomePointers.VALES_OF_ANDUIN).setBanditChance(ExtendedBanditChance.UNCOMMON)
				.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.RARE)
				.addInvasion(ExtendedInvasions.LOTHLORIEN, ExtendedInvasionChance.UNCOMMON)
				//TODO add dalish, iron hills, dorwinion(man) and harad merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 40)
				.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 40).save(pConsumer);
		make(ExtendedBiomePointers.ANDUIN_HILLS).parent(anduin).save(pConsumer);
		make(ExtendedBiomePointers.GLADDEN_FIELDS).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GUNDABAD_WARGS, ExtendedInvasionChance.UNCOMMON)
		//TODO add dalish, iron hills, dorwinion(man) and harad merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 40)
		.addTrader(ExtendedEntities.GALADHRIM_WANDERER.get(), 40).save(pConsumer);
		make(ExtendedBiomePointers.LONG_MARSHES).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.EMYN_MUIL).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.NINDALF).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.DEAD_MARSHES)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.RARE).save(pConsumer);
		// Harad
		ExtendedBiomeInformation southronCoasts = make(ExtendedBiomePointers.SOUTHRON_COASTS).setBanditChance(ExtendedBanditChance.RARE)
				//TODO add nomad, dorwinion(man) (found in in-game testing that they actually spawn) merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.SOUTHRON_COASTS_FOREST).parent(southronCoasts)
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.HARONDOR).setBanditChance(ExtendedBanditChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GONDOR, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.HARNENNOR).setBanditChance(ExtendedBanditChance.RARE)
		.addInvasion(ExtendedInvasions.MORDOR, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.GONDOR, ExtendedInvasionChance.UNCOMMON)
		.addInvasion(ExtendedInvasions.UMBAR, ExtendedInvasionChance.RARE)
		//TODO add nomad, dorwinion(man) (found in in-game testing that they actually spawn) merchants
		.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.HARAD_DESERT).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.HARAD_HALF_DESERT).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.HARAD_DESERT_HILLS).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.LOSTLADEN).setBanditChance(ExtendedBanditChance.RARE).save(pConsumer);
		make(ExtendedBiomePointers.EASTERN_DESOLATION).setConquestRate(0.5f).save(pConsumer);
		// Umbar
		ExtendedBiomeInformation umbar = make(ExtendedBiomePointers.UMBAR).setConquestRate(0.2f).setBanditChance(ExtendedBanditChance.RARE)
				//TODO add nomad, harad, dorwinion(man) (found in in-game testing that they actually spawn) merchants
				.addTrader(ExtendedEntities.ODDMENT_COLLECTOR.get(), 20).save(pConsumer);
		make(ExtendedBiomePointers.UMBAR_FOREST).parent(umbar).save(pConsumer);
		make(ExtendedBiomePointers.UMBAR_HILLS).parent(umbar).save(pConsumer);
	}
}