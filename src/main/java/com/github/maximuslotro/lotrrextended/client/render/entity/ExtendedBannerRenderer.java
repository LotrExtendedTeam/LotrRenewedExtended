package com.github.maximuslotro.lotrrextended.client.render.entity;

import com.github.maximuslotro.lotrrextended.client.render.ExtendedRenderTypes;
import com.github.maximuslotro.lotrrextended.client.render.utils.ExtendedAbstractPlaneRenderer;
import com.github.maximuslotro.lotrrextended.common.entity.special.ExtendedBannerEntity;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Renders an {@link ExtendedBannerEntity} in the world.
 * 
 * <p>
 * When debug mode is enabled, it visualizes the protection range using a wireframe bounding box.
 * </p>
 */
@OnlyIn(Dist.CLIENT)
public class ExtendedBannerRenderer extends EntityRenderer<ExtendedBannerEntity> {
	/**
     * Constructs a new renderer for the {@link ExtendedBannerEntity}.
     *
     * @param entityRenderDispatcher The dispatcher responsible for rendering entities.
     */
	public ExtendedBannerRenderer(EntityRendererManager entityRenderDispatcher) {
		super(entityRenderDispatcher);
	}
	/**
     * Renders the {@link ExtendedBannerEntity}, and if debug rendering is enabled and the protection range is greater than 0,
     * draws a bounding box representing the protected area around the entity.
     *
     * @param pEntity       The entity being rendered.
     * @param pEntityYaw    The yaw of the entity.
     * @param pPartialTicks Partial tick time used for interpolation.
     * @param pMatrixStack  The matrix stack for rendering transforms.
     * @param pBuffer       The rendering buffer.
     * @param pPackedLight  Combined lightmap coordinates.
     */
	@Override
	public void render(ExtendedBannerEntity pEntity, float pEntityYaw, float pPartialTicks, MatrixStack pMatrixStack, IRenderTypeBuffer pBuffer, int pPackedLight) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.renderDebug && pEntity.getProtectionRange() > 0) {
			AxisAlignedBB box = pEntity.getProtectionArea();
			pMatrixStack.pushPose();
			pMatrixStack.translate(-pEntity.getX(), -pEntity.getY(), -pEntity.getZ());
			if(minecraft.options.renderDebugCharts) {
				IVertexBuilder nonCulledLines = pBuffer.getBuffer(ExtendedRenderTypes.THROUGH_WALL_LINES);
				ExtendedAbstractPlaneRenderer.renderLineBox(pMatrixStack, nonCulledLines, box, 25, 153, 255, 255);
				if (pBuffer instanceof IRenderTypeBuffer.Impl) {
					((IRenderTypeBuffer.Impl) pBuffer).endBatch(ExtendedRenderTypes.THROUGH_WALL_LINES);
				}
			}
			RenderSystem.lineWidth(10.0f);
			IVertexBuilder culledLines = pBuffer.getBuffer(RenderType.lines());
			ExtendedAbstractPlaneRenderer.renderLineBox(pMatrixStack, culledLines, pEntity.getProtectionArea(), 0, 255, 0, 255);
			if (pBuffer instanceof IRenderTypeBuffer.Impl) {
				((IRenderTypeBuffer.Impl) pBuffer).endBatch(RenderType.lines());
			}
			pMatrixStack.popPose();
		}
	}

	@Override
	public ResourceLocation getTextureLocation(ExtendedBannerEntity entity) { return null;}

	@Override
	protected boolean shouldShowName(ExtendedBannerEntity pEntity) {
		return false;
	}
}