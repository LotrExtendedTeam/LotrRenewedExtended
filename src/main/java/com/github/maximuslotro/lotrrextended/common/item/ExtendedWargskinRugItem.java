package com.github.maximuslotro.lotrrextended.common.item;

import com.github.maximuslotro.lotrrextended.common.entity.item.ExtendedWargskinRugEntity;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedItems;

import lotr.common.entity.npc.WargType;
import net.minecraft.block.SoundType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class ExtendedWargskinRugItem extends Item {
	private final WargType wargType;

	public ExtendedWargskinRugItem(WargType wargType, Item.Properties pProperties) {
		super(pProperties);
		this.wargType = wargType;
	}

	public static Item getRugForType(WargType wargType) {
		switch(wargType) {
			case GREY:
				return ExtendedItems.GRAY_WARGSKIN_RUG.get();
			case BLACK:
				return ExtendedItems.BLACK_WARGSKIN_RUG.get();
			case SILVER:
				return ExtendedItems.SILVER_WARGSKIN_RUG.get();
			case WHITE:
				return ExtendedItems.WHITE_WARGSKIN_RUG.get();
			case BROWN:
			default:
				return ExtendedItems.BROWN_WARGSKIN_RUG.get();
		}
	}

	@Override
	public ActionResultType useOn(ItemUseContext pContext) {
		BlockItemUseContext placeContext = new BlockItemUseContext(pContext);
		if (!placeContext.canPlace()) {
			return ActionResultType.FAIL;
		}
		World world = pContext.getLevel();
		BlockPos placePos = placeContext.getClickedPos();
		Direction face = pContext.getClickedFace();
		PlayerEntity player = pContext.getPlayer();
		ItemStack stack = pContext.getItemInHand();
		if (player != null && !player.mayUseItemAt(placePos, face, stack)) {
			return ActionResultType.FAIL;
		}
		BlockPos belowPos = placePos.below();
		if (!world.getBlockState(belowPos).isFaceSturdy(world, belowPos, Direction.UP)) {
			return ActionResultType.FAIL;
		}

		// Keep the exact spot clicked, instead of snapping to the block grid
		Vector3d hitOffset = pContext.getClickLocation().subtract(Vector3d.atLowerCornerOf(pContext.getClickedPos()));
		ExtendedWargskinRugEntity rug = new ExtendedWargskinRugEntity(world, this.wargType);
		// The head points towards the player
		rug.moveTo(placePos.getX() + hitOffset.x(), placePos.getY(), placePos.getZ() + hitOffset.z(), pContext.getRotation() + 180.0F, 0.0F);
		if (!world.noCollision(rug) || !world.isUnobstructed(rug) || world.containsAnyLiquid(rug.getBoundingBox())) {
			return ActionResultType.FAIL;
		}

		if (!world.isClientSide) {
			world.addFreshEntity(rug);
			SoundType sound = SoundType.WOOL;
			world.playSound(null, rug.getX(), rug.getY(), rug.getZ(), sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
		}
		stack.shrink(1);
		return ActionResultType.sidedSuccess(world.isClientSide);
	}
}
