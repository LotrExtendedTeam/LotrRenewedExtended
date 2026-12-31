package com.github.maximuslotro.lotrrextended.client.render.entity.model;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.Model;
import net.minecraft.client.renderer.model.ModelRenderer;

/**
 * A warg laid out flat, using the same texture layout as the living warg.
 * The ground is at y = 0.
 */
public class ExtendedWargskinRugModel extends Model {
	private static final float BODY_WIDTH_SCALE = 1.5F;
	private static final float BODY_HEIGHT_SCALE = 0.4F;
	private final Iterable<ModelRenderer> bodyParts;
	private final Iterable<ModelRenderer> otherParts;

	public ExtendedWargskinRugModel() {
		super(RenderType::entityCutoutNoCull);
		this.texWidth = 128;
		this.texHeight = 64;

		ModelRenderer frontBody = new ModelRenderer(this);
		frontBody.setPos(0.0F, -5.5F, 1.0F);
		frontBody.texOffs(0, 38).addBox(-6.0F, -5.5F, -15.0F, 12.0F, 11.0F, 15.0F);

		ModelRenderer backHairR = new ModelRenderer(this);
		backHairR.setPos(-1.0F, -5.5F, -8.0F);
		setRotation(backHairR, 0.0F, 0.0F, -22.5F);
		backHairR.texOffs(36, 13).addBox(0.0F, -4.0F, -7.0F, 0.0F, 4.0F, 14.0F, true);
		frontBody.addChild(backHairR);

		ModelRenderer backHairL = new ModelRenderer(this);
		backHairL.setPos(1.0F, -5.5F, -8.0F);
		setRotation(backHairL, 0.0F, 0.0F, 22.5F);
		backHairL.texOffs(36, 13).addBox(0.0F, -4.0F, -7.0F, 0.0F, 4.0F, 14.0F, true);
		frontBody.addChild(backHairL);

		ModelRenderer backBody = new ModelRenderer(this);
		backBody.setPos(0.0F, -5.2F, 1.0F);
		backBody.texOffs(54, 39).addBox(-5.0F, -4.8F, -2.0F, 10.0F, 10.0F, 15.0F);

		ModelRenderer head = new ModelRenderer(this);
		head.setPos(0.0F, 0.0F, -14.0F);
		head.texOffs(0, 0).addBox(-5.0F, -8.0F, -8.0F, 10.0F, 8.0F, 8.0F);
		head.texOffs(0, 16).addBox(-3.0F, -5.0F, -14.0F, 6.0F, 5.0F, 6.0F);

		ModelRenderer maneR = new ModelRenderer(this);
		maneR.setPos(-5.0F, -4.0F, -3.0F);
		setRotation(maneR, 0.0F, 45.0F, 0.0F);
		maneR.texOffs(28, 0).addBox(-5.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.0F);
		head.addChild(maneR);

		ModelRenderer maneL = new ModelRenderer(this);
		maneL.setPos(5.0F, -4.0F, -3.0F);
		setRotation(maneL, 0.0F, 135.0F, 0.0F);
		maneL.texOffs(28, 0).addBox(-5.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.0F);
		head.addChild(maneL);

		ModelRenderer maneTop = new ModelRenderer(this);
		maneTop.setPos(0.0F, -8.0F, -1.0F);
		setRotation(maneTop, -45.0F, 0.0F, 0.0F);
		maneTop.texOffs(45, 31).addBox(-4.0F, -5.0F, 0.0F, 8.0F, 5.0F, 0.0F);
		head.addChild(maneTop);

		ModelRenderer earR = new ModelRenderer(this);
		earR.setPos(-3.3F, -9.25F, -2.6F);
		setRotation(earR, -15.0F, -60.0F, 0.0F);
		earR.texOffs(36, 4).addBox(-1.0F, -2.5F, -2.0F, 2.0F, 5.0F, 4.0F, true);
		head.addChild(earR);

		ModelRenderer earL = new ModelRenderer(this);
		earL.setPos(3.3F, -9.25F, -2.6F);
		setRotation(earL, -15.0F, 60.0F, 0.0F);
		earL.texOffs(36, 4).addBox(-1.0F, -2.5F, -2.0F, 2.0F, 5.0F, 4.0F);
		head.addChild(earL);

		ModelRenderer tail = new ModelRenderer(this);
		tail.setPos(0.0F, -4.5F, 13.0F);
		tail.texOffs(92, 33).addBox(-2.5F, -0.5F, -0.25F, 5.0F, 5.0F, 13.0F);

		// Legs sit slightly into the ground so that they don't z-fight with the top of the body
		ModelRenderer frontLegR = new ModelRenderer(this);
		frontLegR.setPos(-7.0F, -1.7F, -8.5F);
		setRotation(frontLegR, -20.0F, 0.0F, 90.0F);
		addFrontLegBoxes(frontLegR, false);

		ModelRenderer frontLegL = new ModelRenderer(this);
		frontLegL.setPos(7.0F, -1.7F, -8.5F);
		setRotation(frontLegL, -20.0F, 0.0F, -90.0F);
		addFrontLegBoxes(frontLegL, true);

		ModelRenderer backLegR = new ModelRenderer(this);
		backLegR.setPos(-6.0F, -1.7F, 8.0F);
		setRotation(backLegR, 30.0F, 0.0F, 90.0F);
		addBackLegBoxes(backLegR, false);

		ModelRenderer backLegL = new ModelRenderer(this);
		backLegL.setPos(6.0F, -1.7F, 8.0F);
		setRotation(backLegL, 30.0F, 0.0F, -90.0F);
		addBackLegBoxes(backLegL, true);

		this.bodyParts = ImmutableList.of(frontBody, backBody);
		this.otherParts = ImmutableList.of(head, tail, frontLegR, frontLegL, backLegR, backLegL);
	}

	private static void addFrontLegBoxes(ModelRenderer leg, boolean mirror) {
		leg.texOffs(66, 0).addBox(-2.0F, -4.5F, -4.5F, 4.0F, 11.0F, 8.0F, mirror);
		leg.texOffs(70, 19).addBox(-2.0F, 6.5F, -1.5F, 4.0F, 12.0F, 4.0F, mirror);
	}

	private static void addBackLegBoxes(ModelRenderer leg, boolean mirror) {
		leg.texOffs(102, 16).addBox(-2.0F, 5.0F, 0.0F, 4.0F, 10.0F, 4.0F, mirror);
		leg.texOffs(99, 0).addBox(-2.0F, -4.0F, -3.0F, 4.0F, 9.0F, 7.0F, mirror);
	}

	private static void setRotation(ModelRenderer part, float xDegrees, float yDegrees, float zDegrees) {
		part.xRot = (float)Math.toRadians(xDegrees);
		part.yRot = (float)Math.toRadians(yDegrees);
		part.zRot = (float)Math.toRadians(zDegrees);
	}

	@Override
	public void renderToBuffer(MatrixStack pMatrixStack, IVertexBuilder pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha) {
		pMatrixStack.pushPose();
		pMatrixStack.scale(BODY_WIDTH_SCALE, BODY_HEIGHT_SCALE, 1.0F);
		this.bodyParts.forEach(part -> part.render(pMatrixStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha));
		pMatrixStack.popPose();
		this.otherParts.forEach(part -> part.render(pMatrixStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha));
	}
}
