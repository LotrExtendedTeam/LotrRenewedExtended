package com.github.maximuslotro.lotrrextended.common.item;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedSounds;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ExtendedMatchItem extends Item {

	public ExtendedMatchItem(Properties pProperties) {
		super(pProperties);
	}

	@Override
	public ActionResultType useOn(ItemUseContext pContext) {
		PlayerEntity playerentity = pContext.getPlayer();
		World world = pContext.getLevel();
		BlockPos blockpos = pContext.getClickedPos();
		BlockState blockstate = world.getBlockState(blockpos);
		ItemStack itemstack = pContext.getItemInHand();
		if(CampfireBlock.canLight(blockstate)) {
			world.playSound(playerentity, blockpos, ExtendedSounds.MATCH_USE.get(), SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
			world.setBlock(blockpos, blockstate.setValue(BlockStateProperties.LIT, Boolean.valueOf(true)), 11);
			if(playerentity != null && !playerentity.abilities.instabuild) {
				itemstack.shrink(1);
			}
			return ActionResultType.sidedSuccess(world.isClientSide());
		} else {
			BlockPos blockpos1 = blockpos.relative(pContext.getClickedFace());
			if(AbstractFireBlock.canBePlacedAt(world, blockpos1, pContext.getHorizontalDirection())) {
				world.playSound(playerentity, blockpos1, ExtendedSounds.MATCH_USE.get(), SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
				BlockState blockstate1 = AbstractFireBlock.getState(world, blockpos1);
				world.setBlock(blockpos1, blockstate1, 11);
				if(playerentity instanceof ServerPlayerEntity) {
					CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayerEntity)playerentity, blockpos1, itemstack);
					if(!playerentity.abilities.instabuild) {
						itemstack.shrink(1);
					}
				}
				return ActionResultType.sidedSuccess(world.isClientSide());
			} else {
				return ActionResultType.FAIL;
			}
		}
	}
}