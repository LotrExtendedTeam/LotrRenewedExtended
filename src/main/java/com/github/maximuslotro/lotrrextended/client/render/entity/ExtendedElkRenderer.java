package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.LotrExtendedMod;
import com.github.maximuslotro.lotrrextended.client.render.entity.model.ExtendedElkModel;
import com.github.maximuslotro.lotrrextended.common.entity.passive.ExtendedElkEntity;
import com.mojang.blaze3d.matrix.MatrixStack;

import lotr.client.render.RandomTextureVariants;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.layers.SaddleLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExtendedElkRenderer extends ExtendedMobRenderer<ExtendedElkEntity, ExtendedElkModel<ExtendedElkEntity>> {
	private static final RandomTextureVariants SKINS = RandomTextureVariants.loadSkinsList(LotrExtendedMod.MODID, "textures/entity/animals/elk/skins");
	private static final ResourceLocation SADDLE = new ResourceLocation(LotrExtendedMod.MODID, "textures/entity/animals/elk/saddle.png");
	private static final float BABY_SCALE = 0.5F;

	public ExtendedElkRenderer(EntityRendererManager manager) {
		super(manager, new ExtendedElkModel<>(0.0F), 0.7F);
		this.addLayer(new SaddleLayer<>(this, new ExtendedElkModel<>(0.5F), SADDLE));
	}

	@Override
	protected void scale(ExtendedElkEntity elk, MatrixStack matrixStack, float partialTick) {
		if (elk.isBaby()) {
			matrixStack.scale(BABY_SCALE, BABY_SCALE, BABY_SCALE);
		}
	}

	@Override
	public ResourceLocation getTexture(ExtendedElkEntity elk) {
		return SKINS.getRandomSkin(elk);
	}
}
