package com.github.maximuslotro.lotrrextended.client.render.entity.model;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.renderer.entity.model.AgeableModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ExtendedAurochsModel<T extends MobEntity> extends AgeableModel<T> {
	private static final float DEG_TO_RAD = (float) Math.PI / 180F;

	private final ModelRenderer body;
	private final ModelRenderer legBackRight;
	private final ModelRenderer legBackLeft;
	private final ModelRenderer legFrontRight;
	private final ModelRenderer legFrontLeft;
	private final ModelRenderer tail;
	private final ModelRenderer head;
	private final ModelRenderer horns;

	public ExtendedAurochsModel() {
		super(false, 8.0F, 6.0F);
		texWidth = 128;
		texHeight = 64;

		body = new ModelRenderer(this);
		body.setPos(0.0F, 2.0F, -1.0F);
		body.texOffs(0, 0).addBox(-8.0F, -6.0F, -11.0F, 16.0F, 16.0F, 26.0F, 0.0F, false);
		body.texOffs(28, 42).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 2.0F, 10.0F, 0.0F, false);
		body.texOffs(84, 31).addBox(-3.0F, 10.0F, 4.0F, 6.0F, 1.0F, 6.0F, 0.0F, false);

		legBackRight = createLeg(-5.0F, 9.0F, false);
		legBackLeft = createLeg(5.0F, 9.0F, true);
		legFrontRight = createLeg(-5.0F, -7.0F, false);
		legFrontLeft = createLeg(5.0F, -7.0F, true);

		tail = new ModelRenderer(this);
		tail.setPos(0.0F, 1.0F, 14.0F);
		tail.texOffs(20, 42).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 12.0F, 1.0F, 0.0F, false);

		head = new ModelRenderer(this);
		head.setPos(0.0F, -1.0F, -10.0F);
		head.texOffs(58, 0).addBox(-5.0F, -4.0F, -12.0F, 10.0F, 10.0F, 11.0F, 0.0F, false);
		head.texOffs(89, 0).addBox(-3.0F, 1.0F, -15.0F, 6.0F, 4.0F, 4.0F, 0.0F, false);
		head.texOffs(105, 0).addBox(-8.0F, -2.5F, -7.0F, 3.0F, 2.0F, 1.0F, 0.0F, false);
		head.texOffs(105, 0).addBox(5.0F, -2.5F, -7.0F, 3.0F, 2.0F, 1.0F, 0.0F, true);

		horns = new ModelRenderer(this);
		horns.setPos(0.0F, -3.5F, -5.0F);
		horns.texOffs(98, 21).addBox(-6.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, 0.0F, false);
		head.addChild(horns);

		ModelRenderer hornRightBase = new ModelRenderer(this);
		hornRightBase.setPos(-6.0F, 0.0F, 0.0F);
		setRotationAngle(hornRightBase, 35.0F, -25.0F, 25.0F);
		hornRightBase.texOffs(112, 27).addBox(-5.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, 0.0F, false);
		horns.addChild(hornRightBase);

		ModelRenderer hornRightTip = new ModelRenderer(this);
		hornRightTip.setPos(-5.0F, 0.0F, 0.0F);
		setRotationAngle(hornRightTip, 0.0F, 0.0F, 15.0F);
		hornRightTip.texOffs(114, 31).addBox(-5.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 0.0F, false);
		hornRightBase.addChild(hornRightTip);

		ModelRenderer hornLeftBase = new ModelRenderer(this);
		hornLeftBase.setPos(6.0F, 0.0F, 0.0F);
		setRotationAngle(hornLeftBase, 35.0F, 25.0F, -25.0F);
		hornLeftBase.texOffs(112, 27).addBox(-1.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, 0.0F, true);
		horns.addChild(hornLeftBase);

		ModelRenderer hornLeftTip = new ModelRenderer(this);
		hornLeftTip.setPos(5.0F, 0.0F, 0.0F);
		setRotationAngle(hornLeftTip, 0.0F, 0.0F, -15.0F);
		hornLeftTip.texOffs(114, 31).addBox(-1.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, 0.0F, true);
		hornLeftBase.addChild(hornLeftTip);
	}

	private ModelRenderer createLeg(float x, float z, boolean mirror) {
		ModelRenderer leg = new ModelRenderer(this);
		leg.setPos(x, 12.0F, z);
		leg.texOffs(0, 42).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F, 0.0F, mirror);
		return leg;
	}

	@Override
	protected Iterable<ModelRenderer> headParts() {
		return ImmutableList.of(this.head);
	}

	@Override
	protected Iterable<ModelRenderer> bodyParts() {
		return ImmutableList.of(this.body, this.legBackRight, this.legBackLeft, this.legFrontRight, this.legFrontLeft, this.tail);
	}

	@Override
	public void setupAnim(T aurochs, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.horns.visible = !this.young;

		this.head.xRot = headPitch * DEG_TO_RAD + MathHelper.cos(limbSwing * 0.2F) * limbSwingAmount * 0.4F;
		this.head.yRot = netHeadYaw * DEG_TO_RAD;
		if (aurochs.isAggressive()) {
			// Lower the horns to charge
			this.head.xRot += 15.0F * DEG_TO_RAD;
		}

		float swing = MathHelper.cos(limbSwing * 0.4F) * limbSwingAmount * 0.8F;
		this.legBackRight.xRot = swing;
		this.legBackLeft.xRot = -swing;
		this.legFrontRight.xRot = -swing;
		this.legFrontLeft.xRot = swing;
	}

	private static void setRotationAngle(ModelRenderer part, float xDegrees, float yDegrees, float zDegrees) {
		part.xRot = xDegrees * DEG_TO_RAD;
		part.yRot = yDegrees * DEG_TO_RAD;
		part.zRot = zDegrees * DEG_TO_RAD;
	}
}
