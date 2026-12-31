package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.client.render.entity.model.ExtendedWargskinRugModel;
import com.github.maximuslotro.lotrrextended.common.entity.item.ExtendedWargskinRugEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

public class ExtendedWargskinRugRenderer extends EntityRenderer<ExtendedWargskinRugEntity> {
	private final ExtendedWargskinRugModel model = new ExtendedWargskinRugModel();

	public ExtendedWargskinRugRenderer(EntityRendererManager pRenderManager) {
		super(pRenderManager);
	}

	@Override
	public void render(ExtendedWargskinRugEntity pEntity, float pEntityYaw, float pPartialTicks, MatrixStack pMatrixStack, IRenderTypeBuffer pBuffer, int pPackedLight) {
		pMatrixStack.pushPose();
		pMatrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - pEntityYaw));
		pMatrixStack.scale(-1.0F, -1.0F, 1.0F);
		IVertexBuilder vertexBuilder = pBuffer.getBuffer(this.model.renderType(this.getTextureLocation(pEntity)));
		this.model.renderToBuffer(pMatrixStack, vertexBuilder, pPackedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		pMatrixStack.popPose();
		super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(ExtendedWargskinRugEntity pEntity) {
		return pEntity.getWargType().getTexture();
	}
}
