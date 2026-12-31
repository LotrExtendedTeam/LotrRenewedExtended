package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.client.render.entity.model.ExtendedAurochsModel;
import com.github.maximuslotro.lotrrextended.common.entity.passive.ExtendedAurochsEntity;

import lotr.client.render.RandomTextureVariants;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExtendedAurochsRenderer extends ExtendedMobRenderer<ExtendedAurochsEntity, ExtendedAurochsModel<ExtendedAurochsEntity>> {
	private static final RandomTextureVariants SKINS = RandomTextureVariants.loadSkinsList(LotrExtendedMod.MODID, "textures/entity/animals/aurochs");

	public ExtendedAurochsRenderer(EntityRendererManager manager) {
		super(manager, new ExtendedAurochsModel<>(), 0.7F);
	}

	@Override
	public ResourceLocation getTexture(ExtendedAurochsEntity aurochs) {
		return SKINS.getRandomSkin(aurochs);
	}
}
