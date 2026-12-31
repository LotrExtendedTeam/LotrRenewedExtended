package com.github.maximuslotro.lotrrextended.client.render.entity.model;

import com.github.maximuslotro.lotrrextended.common.entity.passive.ExtendedElkEntity;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import lotr.common.util.CalendarUtil;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExtendedElkModel<T extends ExtendedElkEntity> extends SegmentedModel<T> {
	private static final float DEG_TO_RAD = (float)Math.PI / 180.0F;
	private static final float RED_NOSE_STRENGTH = 0.6F;

	private final ModelRenderer body;
	private final ModelRenderer rightHindLeg;
	private final ModelRenderer leftHindLeg;
	private final ModelRenderer rightFrontLeg;
	private final ModelRenderer leftFrontLeg;
	private final ModelRenderer head;
	private final ModelRenderer antlers;
	private final ModelRenderer nose;
	private final ModelRenderer redNose;
	private float standAnim;

	public ExtendedElkModel(float inflate) {
		this.texWidth = 128;
		this.texHeight = 64;

		this.body = new ModelRenderer(this);
		this.body.setPos(0.0F, 4.0F, 9.0F);
		this.body.texOffs(0, 0).addBox(-6.0F, -4.0F, -21.0F, 12.0F, 11.0F, 26.0F, inflate, false);
		ModelRenderer tail = new ModelRenderer(this);
		tail.texOffs(0, 54).addBox(-1.0F, -5.0F, 2.0F, 2.0F, 2.0F, 8.0F, inflate, false);
		tail.xRot = -60.0F * DEG_TO_RAD;
		this.body.addChild(tail);

		this.rightHindLeg = new ModelRenderer(this);
		this.rightHindLeg.setPos(-4.0F, 3.0F, 8.0F);
		this.rightHindLeg.texOffs(42, 37).addBox(-5.5F, 0.0F, -3.0F, 7.0F, 11.0F, 8.0F, inflate, false);
		this.rightHindLeg.texOffs(26, 37).addBox(-4.0F, 11.0F, -1.0F, 4.0F, 10.0F, 4.0F, inflate, false);

		this.leftHindLeg = new ModelRenderer(this);
		this.leftHindLeg.setPos(4.0F, 3.0F, 8.0F);
		this.leftHindLeg.texOffs(42, 37).addBox(-1.5F, 0.0F, -3.0F, 7.0F, 11.0F, 8.0F, inflate, true);
		this.leftHindLeg.texOffs(26, 37).addBox(0.0F, 11.0F, -1.0F, 4.0F, 10.0F, 4.0F, inflate, true);

		this.rightFrontLeg = new ModelRenderer(this);
		this.rightFrontLeg.setPos(-4.0F, 4.0F, -6.0F);
		this.rightFrontLeg.texOffs(0, 37).addBox(-4.5F, 0.0F, -3.0F, 6.0F, 10.0F, 7.0F, inflate, false);
		this.rightFrontLeg.texOffs(26, 37).addBox(-3.5F, 10.0F, -2.0F, 4.0F, 10.0F, 4.0F, inflate, false);

		this.leftFrontLeg = new ModelRenderer(this);
		this.leftFrontLeg.setPos(4.0F, 4.0F, -6.0F);
		this.leftFrontLeg.texOffs(0, 37).addBox(-1.5F, 0.0F, -3.0F, 6.0F, 10.0F, 7.0F, inflate, true);
		this.leftFrontLeg.texOffs(26, 37).addBox(-0.5F, 10.0F, -2.0F, 4.0F, 10.0F, 4.0F, inflate, true);

		this.head = new ModelRenderer(this);
		this.head.setPos(0.0F, 4.0F, -10.0F);
		this.head.texOffs(50, 0).addBox(-2.0F, -10.0F, -4.0F, 4.0F, 12.0F, 8.0F, inflate, false);
		this.head.texOffs(74, 0).addBox(-3.0F, -16.0F, -8.0F, 6.0F, 6.0F, 13.0F, inflate, false);
		this.head.texOffs(50, 20).addBox(-2.0F, -18.0F, 3.0F, 1.0F, 2.0F, 1.0F, inflate, false);
		this.head.texOffs(50, 20).addBox(1.0F, -18.0F, 3.0F, 1.0F, 2.0F, 1.0F, inflate, true);

		this.nose = new ModelRenderer(this);
		this.nose.texOffs(56, 20).addBox(-1.0F, -14.5F, -9.0F, 2.0F, 2.0F, 1.0F, inflate, false);
		// Uses the pale antler texture, as the nose itself is too dark to tint
		this.redNose = new ModelRenderer(this);
		this.redNose.texOffs(0, 1).addBox(-1.0F, -14.5F, -9.0F, 2.0F, 2.0F, 1.0F, inflate, false);

		this.antlers = new ModelRenderer(this);
		this.head.addChild(this.antlers);
		addAntlerPair(0, 10.0F, -19.0F, 12.0F, -65.0F, inflate);
		addAntlerPair(4, -3.0F, -23.6F, 8.0F, -15.0F, inflate);
		addAntlerPair(8, -8.0F, -36.0F, 16.0F, -15.0F, inflate);
		addAntlerPair(12, 7.5F, -35.0F, 10.0F, -50.0F, inflate);
	}

	private void addAntlerPair(int texU, float x, float y, float length, float angle, float inflate) {
		ModelRenderer right = new ModelRenderer(this);
		right.texOffs(texU, 0).addBox(x, y, 2.5F, 1.0F, length, 1.0F, inflate, false);
		right.zRot = angle * DEG_TO_RAD;
		this.antlers.addChild(right);

		ModelRenderer left = new ModelRenderer(this);
		left.texOffs(texU, 0).addBox(-x - 1.0F, y, 2.5F, 1.0F, length, 1.0F, inflate, true);
		left.zRot = -angle * DEG_TO_RAD;
		this.antlers.addChild(left);
	}

	@Override
	public Iterable<ModelRenderer> parts() {
		return ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg, this.rightFrontLeg, this.leftFrontLeg, this.head);
	}

	/**
	 * The nose is rendered apart from the head so that it can be red at Christmas
	 */
	@Override
	public void renderToBuffer(MatrixStack pMatrixStack, IVertexBuilder pBuffer, int pPackedLight, int pPackedOverlay, float pRed, float pGreen, float pBlue, float pAlpha) {
		super.renderToBuffer(pMatrixStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha);
		if (CalendarUtil.isChristmas()) {
			this.redNose.copyFrom(this.nose);
			this.redNose.render(pMatrixStack, pBuffer, pPackedLight, pPackedOverlay, pRed * RED_NOSE_STRENGTH, 0.0F, 0.0F, pAlpha);
		} else {
			this.nose.render(pMatrixStack, pBuffer, pPackedLight, pPackedOverlay, pRed, pGreen, pBlue, pAlpha);
		}
	}

	@Override
	public void prepareMobModel(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTick) {
		this.standAnim = pEntity.getStandAnim(pPartialTick);
	}

	@Override
	public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
		float rear = this.standAnim;
		float ground = 1.0F - rear;

		this.antlers.visible = !pEntity.isBaby();

		this.head.y = -6.0F * rear + 4.0F * ground;
		this.head.z = -1.0F * rear - 10.0F * ground;
		this.head.xRot = (20.0F + pHeadPitch) * DEG_TO_RAD * ground;
		this.head.yRot = pNetHeadYaw * DEG_TO_RAD * ground;
		if (pLimbSwingAmount > 0.2F) {
			this.head.xRot += MathHelper.cos(pLimbSwing * 0.3F) * 0.1F * pLimbSwingAmount;
		}
		this.nose.copyFrom(this.head);

		this.body.xRot = -45.0F * DEG_TO_RAD * rear;

		float legSwing = MathHelper.cos(pLimbSwing * 0.4F + (float)Math.PI) * pLimbSwingAmount * ground;
		float hindLegRear = 15.0F * DEG_TO_RAD * rear;
		this.rightHindLeg.xRot = hindLegRear + legSwing;
		this.leftHindLeg.xRot = hindLegRear - legSwing;

		float frontLegRear = -60.0F * DEG_TO_RAD;
		float frontLegKick = MathHelper.cos(pAgeInTicks * 0.4F + (float)Math.PI);
		this.rightFrontLeg.xRot = (frontLegRear - frontLegKick) * rear - legSwing * 0.8F;
		this.leftFrontLeg.xRot = (frontLegRear + frontLegKick) * rear + legSwing * 0.8F;
		this.rightFrontLeg.y = this.leftFrontLeg.y = -2.0F * rear + 4.0F * ground;
		this.rightFrontLeg.z = this.leftFrontLeg.z = -2.0F * rear - 6.0F * ground;
	}
}
