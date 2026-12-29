package com.github.maximuslotro.lotrrextended.client.render.block;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedBarsBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedBerryHedgeBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedBirdcageBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedChainBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedCrucibleBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedCrystalChandelierBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedFireBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedFlowerBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedFlowerEffectlessBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedHangingBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedLanternBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedLanternNumenoreanBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedLargeFlowerPotBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedLeavesBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedMEBannerBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedMEBannerWallBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedMossCarpetBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedOrcBombBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedSaplingBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedVineBlock;
import com.github.maximuslotro.lotrrextended.common.block.ExtendedWargCarpetBlock;
import com.github.maximuslotro.lotrrextended.common.block.beds.ExtendedBedBlock;
import com.github.maximuslotro.lotrrextended.common.block.beds.ExtendedFullModelBedBlock;
import com.github.maximuslotro.lotrrextended.common.block.containers.ExtendedLargePotBlock;
import com.github.maximuslotro.lotrrextended.common.block.containers.ExtendedReedBasketBlock;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedBlocks;

import lotr.common.block.ChandelierBlock;
import lotr.common.block.FallenLeavesBlock;
import lotr.common.block.GateBlock;
import lotr.common.block.NonWaterloggableLanternBlock;
import net.minecraft.block.Block;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.model.RenderMaterial;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.RegistryObject;

public class ExtendedBlockRenderer {
	public static final ResourceLocation STONE_CHEST = createNewChestModel("stone_chest");
	public static final RenderMaterial STONE_CHEST_MATERIAL = new RenderMaterial(Atlases.CHEST_SHEET, STONE_CHEST);
	public static final ResourceLocation STRAW_BED = createNewBedModel("straw_bed");
	public static final RenderMaterial STRAW_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, STRAW_BED);
	public static final ResourceLocation ORC_BED = createNewBedModel("orc_bed");
	public static final RenderMaterial ORC_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, ORC_BED);
	public static final ResourceLocation BLACK_FUR_BED = createNewBedModel("black_fur_bed");
	public static final RenderMaterial BLACK_FUR_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, BLACK_FUR_BED);
	public static final ResourceLocation FUR_BED = createNewBedModel("fur_bed");
	public static final RenderMaterial FUR_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, FUR_BED);
	public static final ResourceLocation GRAY_FUR_BED = createNewBedModel("gray_fur_bed");
	public static final RenderMaterial GRAY_FUR_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, GRAY_FUR_BED);
	public static final ResourceLocation SILVER_FUR_BED = createNewBedModel("silver_fur_bed");
	public static final RenderMaterial SILVER_FUR_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, SILVER_FUR_BED);
	public static final ResourceLocation WHITE_FUR_BED = createNewBedModel("white_fur_bed");
	public static final RenderMaterial WHITE_FUR_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, WHITE_FUR_BED);
	public static final ResourceLocation DWARVEN_BED = createNewBedModel("dwarven_bed");
	public static final RenderMaterial DWARVEN_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, DWARVEN_BED);
	public static final ResourceLocation HIGH_ELVEN_BED = createNewBedModel("high_elven_bed");
	public static final RenderMaterial HIGH_ELVEN_BED_MATERIAL = new RenderMaterial(Atlases.BED_SHEET, HIGH_ELVEN_BED);

	public static ResourceLocation createNewChestModel(String name) {
		return new ResourceLocation(LotrExtendedMod.MODID, "entity/chest/"+name);
	}

	public static ResourceLocation createNewBedModel(String name) {
		return new ResourceLocation(LotrExtendedMod.MODID, "entity/bed/"+name);
	}

	public static void addStupidChestTexturesTookMeSeveralDaysToGetThisRight(TextureStitchEvent.Pre event) {
		if (event.getMap().location().equals(Atlases.CHEST_SHEET)) {
			event.addSprite(STONE_CHEST);
		}
		if (event.getMap().location().equals(Atlases.BED_SHEET)) {
			event.addSprite(STRAW_BED);
			event.addSprite(ORC_BED);
			event.addSprite(BLACK_FUR_BED);
			event.addSprite(FUR_BED);
			event.addSprite(GRAY_FUR_BED);
			event.addSprite(SILVER_FUR_BED);
			event.addSprite(WHITE_FUR_BED);
			event.addSprite(DWARVEN_BED);
			event.addSprite(HIGH_ELVEN_BED);
		}
	}

	public static void setupBlockRenderers() {
		for(RegistryObject<Block> reg: ExtendedBlocks.BLOCKS.getEntries()) {
			Block block = reg.get();
			if (block instanceof ChandelierBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if (block instanceof ExtendedSaplingBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if (block instanceof ExtendedLeavesBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if (block instanceof FallenLeavesBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof ExtendedBedBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedFullModelBedBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedReedBasketBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedHangingBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedMEBannerBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedMEBannerWallBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedWargCarpetBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if (block instanceof TorchBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if (block instanceof ExtendedBarsBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof ExtendedMossCarpetBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedFireBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedLargePotBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedChainBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof ExtendedVineBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedLargeFlowerPotBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedBirdcageBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedCrucibleBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedBerryHedgeBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof ExtendedOrcBombBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if (block instanceof GateBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof ExtendedCrystalChandelierBlock) {
				if(ModList.get().isLoaded("optfine")){
					RenderTypeLookup.setRenderLayer(block, RenderType.translucent());
				}else {
					RenderTypeLookup.setRenderLayer(block, RenderType.solid());
				}
			}else if (block instanceof ExtendedLanternBlock || block instanceof NonWaterloggableLanternBlock) {
				if (block instanceof ExtendedLanternNumenoreanBlock) {
					RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
					continue;
				}
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
				continue;
			}else if(block instanceof ExtendedBarsBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutoutMipped());
			}else if(block instanceof CropsBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedFlowerBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof ExtendedFlowerEffectlessBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof TrapDoorBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof FlowerPotBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}else if(block instanceof DoorBlock) {
				RenderTypeLookup.setRenderLayer(block, RenderType.cutout());
			}
		}
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.BLACKBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.BLUEBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.CRANBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.ELDERBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.RASPBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.WILDBERRY_BUSH.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.GRASS_BLOCK_SLAB.get(), RenderType.cutoutMipped());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.GLASS_BOTTLE.get(), RenderType.translucent());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.STONEROOT.get(), RenderType.cutout());
		RenderTypeLookup.setRenderLayer(ExtendedBlocks.RIVERWEED.get(), RenderType.cutout());
	}
}
