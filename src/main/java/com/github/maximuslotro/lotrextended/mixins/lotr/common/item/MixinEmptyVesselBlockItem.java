package com.github.maximuslotro.lotrextended.mixins.lotr.common.item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import lotr.common.item.EmptyVesselBlockItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemUseContext;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;

@Mixin(EmptyVesselBlockItem.class)
public class MixinEmptyVesselBlockItem {

	/**
	 * Vessels can only be placed in water while sneaking. Without sneaking, pass instead of
	 * failing, as a failed result stops the game from going on to fill the vessel with water.
	 *
	 * @param context the context of the item use
	 * @param cir     the callback used to return early
	 */
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	public void useOn$Extended(ItemUseContext context, CallbackInfoReturnable<ActionResultType> cir) {
		PlayerEntity player = context.getPlayer();
		if (player == null || player.isSecondaryUseActive()) {
			return;
		}
		BlockPos placePos = new BlockItemUseContext(context).getClickedPos();
		if (context.getLevel().getFluidState(placePos).is(FluidTags.WATER)) {
			cir.setReturnValue(ActionResultType.PASS);
		}
	}
}
