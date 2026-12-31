package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.common.entity.passive.ExtendedAurochsEntity;
import com.github.maximuslotro.lotrrextended.common.entity.passive.ExtendedKineOfArawEntity;
import com.mojang.blaze3d.matrix.MatrixStack;

import lotr.client.render.RandomTextureVariants;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExtendedKineOfArawRenderer extends ExtendedAurochsRenderer {
	private static final RandomTextureVariants SKINS = RandomTextureVariants.loadSkinsList(LotrExtendedMod.MODID, "textures/entity/animals/kine_of_araw");

	public ExtendedKineOfArawRenderer(EntityRendererManager manager) {
		super(manager);
		this.shadowRadius *= ExtendedKineOfArawEntity.SCALE;
	}

	@Override
	public ResourceLocation getTexture(ExtendedAurochsEntity kine) {
		return SKINS.getRandomSkin(kine);
	}

	@Override
	protected void scale(ExtendedAurochsEntity kine, MatrixStack matrixStack, float partialTicks) {
		matrixStack.scale(ExtendedKineOfArawEntity.SCALE, ExtendedKineOfArawEntity.SCALE, ExtendedKineOfArawEntity.SCALE);
	}
}
