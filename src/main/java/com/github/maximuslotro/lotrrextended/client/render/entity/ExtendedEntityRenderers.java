package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedEntitiesNew;

import lotr.client.render.entity.*;
import lotr.common.init.ExtendedEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ExtendedEntityRenderers {
	public static void registerEntityRenderers() {
		ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.ODDMENT_COLLECTOR.get(), ExtendedOddmentCollectorRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BARROW_WIGHT.get(), ExtendedBarrowWightRenderer::new);
		// Galadhrim
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GALADHRIM_WANDERER.get(), ExtendedGaladhrimWandererRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GALADHRIM_LORD.get(), ExtendedGaladhrimElfTraderRenderer::new);
		// Animals
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUCK.get(), ExtendedDuckRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HORSE_BOAR.get(), ExtendedBoarRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HEDGEHOG.get(), ExtendedHedgehogRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.CRABAN.get(), ExtendedCrabanRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.AUROCHS.get(), ExtendedAurochsRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.KINE_OF_ARAW.get(), ExtendedKineOfArawRenderer::new);
		// Projectiles
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUCK_EGG_ENTITY.get(), manager -> new SpriteRenderer<>(manager, itemRenderer));
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.THROWN_CONKER.get(), manager -> new SpriteRenderer<>(manager, itemRenderer));
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.THROWN_AXE.get(), ExtendedThrowableAxeRenderer::new);
		// Special
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BANNER_HOLDER.get(), ExtendedBannerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.CHAIR.get(), ExtendedNullEntityRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.STRUCTURE_ENTITY_SPAWNER.get(), ExtendedStructureSpawnerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.RESPAWNER_ENTITY.get(), ExtendedRespawnerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.INVASION_SPAWNER.get(), ExtendedInvasionSpawnerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.TAPESTRY.get(), ExtendedTapestryRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.ORC_BOMB.get(), ExtendedOrcBombRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntitiesNew.BOAT.get(), ExtendedBoatRenderer::new);
		// Hobbit
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HOBBIT_BARTENDER.get(), ExtendedHobbitBartenderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HOBBIT_FARMER.get(), ExtendedHobbitFarmerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HOBBIT_FARMHAND.get(), HobbitRenderer::new);
		// Gundabad
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GUNDABAD_CAMP_TRADER.get(), ExtendedSmallOrcTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GUNDABAD_ORC_CHIEFTAIN.get(), ExtendedLargeOrcTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GUNDABAD_URUK.get(), LargeOrcRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GUNDABAD_URUK_ARCHER.get(), LargeOrcRenderer::new);
		// Bree
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_MERCHANT.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_SHERIFF.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_FARMER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_POTTER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_BAKER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_BUTCHER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_LUMBERMAN.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_STONEMASON.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_SMITH.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_INNKEEPER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_FLORIST.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_CHEESEMONGER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_LEATHERWORKER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_BREWER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_STABLEMASTER.get(), ExtendedBreeManTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_POTTER.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_BAKER.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_BUTCHER.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_INNKEEPER.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_FLORIST.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_HOBBIT_BREWER.get(), ExtendedBreeHobbitTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BREE_FARMHAND.get(), BreeManRenderer::new);
		// Ranger North
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNEDAIN_RANGER.get(), ExtendedDunedainRangerRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNEDAIN_RANGER_CAPTAIN.get(), ExtendedDunedainRangerCaptainRenderer::new);
		// Blue Mountains
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_MOUNTAINS_MERCHANT.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_MINER.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_SMITH.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_COMMANDER.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_BARTENDER.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_BUTCHER.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_STONEMASON.get(), ExtendedBlueMountainsTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BLUE_DWARVEN_AXE_THROWER.get(), BlueDwarfRenderer::new);
		// Dwarven
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DWARVEN_MINER.get(), ExtendedDurinsFolkTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DWARVEN_SMITH.get(), ExtendedDurinsFolkTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DWARVEN_COMMANDER.get(), ExtendedDurinsFolkTraderRenderer::new);
		// Rivendell
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.RIVENDELL_CAPTAIN.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.RIVENDELL_SMITH.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.RIVENDELL_WEAVER.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.IMLADRIS_GUARD.get(), HighElfRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.ELROND.get(), ExtendedElrondRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.RIVENDELL_WANDERER.get(), ExtendedRivendellWandererRenderer::new);
		// Lindon
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.LINDON_LORD.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.LINDON_SMITH.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.LINDON_WEAVER.get(), ExtendedHighElfTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.LINDON_FLORIST.get(), ExtendedHighElfTraderRenderer::new);
		// Special
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.TOLKIEN.get(), ExtendedTolkienRenderer::new);
		// Bandit
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.BANDIT.get(), ExtendedBanditRenderer::new);
		// Isengard
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.URUK_SUPPLIER.get(), ExtendedUrukTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.URUK_SMITH.get(), ExtendedUrukTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.URUK_CAPTAIN.get(), ExtendedUrukTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.URUK_BERSERKER.get(), UrukRenderer::new);
		// Dunlending
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_WARLORD.get(), ExtendedDunlendingTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_AXE_THROWER.get(), DunlendingRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_BERSERKER.get(), DunlendingRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_BARTENDER.get(), ExtendedDunlendingTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_SMITH.get(), ExtendedDunlendingTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_FARMER.get(), ExtendedDunlendingTraderRenderer::new);
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DUNLENDING_FARMHAND.get(), DunlendingRenderer::new);
		// Dale
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.DALE_CAPTAIN.get(), ExtendedDaleSoldierTraderRenderer::new);
		// Coast Southrons
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.COAST_SOUTHRON_WARLORD.get(), ExtendedCoastSouthronWarriorTraderRenderer::new);
		// Gondor
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.GONDOR_CAPTAIN.get(), ExtendedGondorSoldierTraderRenderer::new);
		// Mordor
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.MORDOR_ORC_COMMANDER.get(), LargeOrcRenderer::new);
		// Rohan
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.ROHIRRIM_MARSHAL.get(), ExtendedRohanWarriorTraderRenderer::new);
		// Wood Elves
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.WOOD_ELF_CAPTAIN.get(), ExtendedWoodElfTraderRenderer::new);
		// Umbar
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.UMBAR_CAPTAIN.get(), ExtendedCoastSouthronWarriorTraderRenderer::new);
		// Harnennor
		RenderingRegistry.registerEntityRenderingHandler(ExtendedEntities.HARNENNOR_WARLORD.get(), ExtendedHarnennorWarriorTraderRenderer::new);
	}
}
