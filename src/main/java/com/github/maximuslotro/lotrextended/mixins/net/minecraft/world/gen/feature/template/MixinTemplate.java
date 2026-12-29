package com.github.maximuslotro.lotrextended.mixins.net.minecraft.world.gen.feature.template;

import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import com.github.maximuslotro.lotrrextended.common.signprocessors.ExtendedSignTemplateHandler;
import com.github.maximuslotro.lotrrextended.common.tileentity.ExtendedStoneTextSignTileEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.Template.BlockInfo;

/**
 * Mixin targeting {@link Template} to inject randomized sign text during
 * structure placement and backport entity yaw calculation.
 * @Mixin (Template.class)
 */
@Mixin(Template.class)
public class MixinTemplate {
	/**
	 * Replaces {@code #}-prefixed placeholder lines on {@link SignTileEntity} and
	 * {@link ExtendedStoneTextSignTileEntity} during template placement.
	 *
	 * @param pServerLevel      the server-level world where placement occurs
	 * @param posStart          the starting position for the structure
	 * @param posEnd            the ending position for the structure
	 * @param pSettings         placement settings (rotation, mirroring, etc.)
	 * @param pRandom           random instance for randomized text substitution
	 * @param pFlags            block placement flags
	 * @param ci                callback returnable from injection
	 * @param list              list of block info entries for placement
	 * @param mutableboundingbox bounding box being updated
	 * @param list1             special positions for post-processing
	 * @param list2             tile entity NBT data to be applied
	 * @param i                 loop variable (X coord)
	 * @param j                 loop variable (Y coord)
	 * @param k                 loop variable (Z coord)
	 * @param l                 loop variable (X1 coord)
	 * @param i1                loop variable (Y1 coord)
	 * @param j1                loop variable (Z1 coord)
	 * @param var17             iterator over block info entries
	 * @param template$blockinfo current block info entry
	 * @param blockpos          block position being processed
	 * @param fluidstate        fluid state at this position
	 * @param blockstate        block state at this position
	 * @param tileentity1       block entity being processed
	 * @Inject (method = "placeInWorld(Lnet/minecraft/world/IServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/gen/feature/template/PlacementSettings;Ljava/util/Random;I)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntity;rotate(Lnet/minecraft/util/Rotation;)V", shift = At.Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
	 */
	@Inject(method = "placeInWorld(Lnet/minecraft/world/IServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;"
			+ "Lnet/minecraft/world/gen/feature/template/PlacementSettings;Ljava/util/Random;I)Z", 
			at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntity;rotate(Lnet/minecraft/util/Rotation;)V", shift = At.Shift.AFTER),
			locals = LocalCapture.CAPTURE_FAILHARD)
	public void handleTileEntities(IServerWorld pServerLevel, BlockPos posStart, BlockPos posEnd, PlacementSettings pSettings, Random pRandom, int pFlags, CallbackInfoReturnable<Boolean> ci,
			List<Template.BlockInfo> list, MutableBoundingBox mutableboundingbox, List<BlockPos> list1, List<Pair<BlockPos, CompoundNBT>> list2, int i, int j, int k, int l, int i1, int j1,
			Iterator<BlockInfo> var17, BlockInfo template$blockinfo, BlockPos blockpos, FluidState fluidstate, BlockState blockstate, TileEntity tileentity1) {
		ExtendedSignTemplateHandler.handleTileEntities(pRandom, tileentity1);
	}
	/**
	 * Adjusts the entity's yaw using the active {@link PlacementSettings} before moving it.
	 *
	 * @param entity    entity being positioned
	 * @param x         target X coordinate
	 * @param y         target Y coordinate
	 * @param z         target Z coordinate
	 * @param yaw       original yaw argument
	 * @param pitch     original pitch argument
	 * @param original  wrapped {@code moveTo} call
	 * @param placement placement settings captured from the lambda arguments
	 */
	@SuppressWarnings("target")
	@WrapOperation(method = "lambda$addEntitiesToWorld$5(Lnet/minecraft/world/gen/feature/template/PlacementSettings;Lnet/minecraft/util/math/vector/Vector3d;Lnet/minecraft/world/IServerWorld;Lnet/minecraft/nbt/CompoundNBT;Lnet/minecraft/entity/Entity;)V",
	at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;moveTo(DDDFF)V"))
	private static void backport$fixEntityYaw$Extended(Entity entity, double x, double y, double z, float yaw, float pitch, Operation<Void> original, @Local(argsOnly = true) PlacementSettings placement) {
		if(placement != null) {
			float f = entity.rotate(placement.getRotation());
			f += entity.mirror(placement.getMirror()) - entity.yRot;
			yaw = f;
		}
		original.call(entity, x, y, z, yaw, pitch);
	}
}
