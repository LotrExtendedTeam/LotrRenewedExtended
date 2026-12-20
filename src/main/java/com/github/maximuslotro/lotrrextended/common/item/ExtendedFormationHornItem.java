package com.github.maximuslotro.lotrrextended.common.item;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedUnitFormation;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedUnitOrders;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedBlocks;
import com.github.maximuslotro.lotrrextended.common.init.ExtendedSounds;

import com.github.maximuslotro.lotrrextended.common.utils.ExtendedClientsideSeparatedScreenHandler;

import lotr.common.entity.npc.ExtendedINPCEntity;
import lotr.common.entity.npc.NPCEntity;
import lotr.common.entity.npc.data.ExtendedNpcHiredUnitInfoHolder;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

public class ExtendedFormationHornItem extends Item {
	public static final String FORMATION = "formation";
	public static final String SQUAD = "squad";

	public ExtendedFormationHornItem(Properties properties) {
		super(properties);
	}

	@Override
	public UseAction getUseAnimation(ItemStack p_77661_1_) {
		return UseAction.BOW;
	}

	@Override
	public int getUseDuration(ItemStack p_77626_1_) {
		return 40;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, World world, LivingEntity entityplayer) {
		if (!world.isClientSide() && entityplayer instanceof PlayerEntity) {
			PlayerEntity player = (PlayerEntity) entityplayer;
			ExtendedUnitFormation next = itemstack.hasTag() && itemstack.getTag().contains(FORMATION)
				? getFormation(itemstack).next()
				: ExtendedUnitFormation.NONE.next();
			setFormation(itemstack, next);

			AxisAlignedBB area = new AxisAlignedBB(player.blockPosition()).inflate(64);
			List<NPCEntity> units = world.getEntitiesOfClass(NPCEntity.class, area,
				unit -> isValidUnit(unit, itemstack, player, ExtendedUnitOrders.FOLLOW_PLAYER, true));
			if (next == ExtendedUnitFormation.NONE) {
				for (NPCEntity unit : units) {
					ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) unit).getUnitInfo();
					unitInfo.trySetOrders(ExtendedUnitOrders.FOLLOW_PLAYER);
					unitInfo.setFormation(ExtendedUnitFormation.NONE);
					unitInfo.setFormationSlot(-1);
					unitInfo.setFormationSize(0);
				}
				world.playSound(null, entityplayer.blockPosition(), ExtendedSounds.HORN_BLOW.get(), SoundCategory.PLAYERS, 4.0F, 1.0F);
				return itemstack;
			}
			assignFormationSlots(units, next);
			for (NPCEntity unit : units) {
				ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) unit).getUnitInfo();
				unitInfo.trySetOrders(ExtendedUnitOrders.FORMATION);
			}
			world.playSound(null, entityplayer.blockPosition(), ExtendedSounds.HORN_BLOW.get(), SoundCategory.PLAYERS, 4.0F, 1.0F);
		}
		return itemstack;
	}

	private boolean isValidUnit(NPCEntity entity, ItemStack itemstack, LivingEntity player,
			ExtendedUnitOrders requiredOrder, boolean allowFormation) {
		if(entity instanceof ExtendedINPCEntity) {
			ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) entity).getUnitInfo();
			return unitInfo.isNpcActiveDuty() && unitInfo.getOwnerUUID().equals(player.getUUID()) 
				&& unitInfo.isSquad(getSquad(itemstack))
				&& (unitInfo.getOrders() == requiredOrder
					|| (allowFormation && unitInfo.getOrders() == ExtendedUnitOrders.FORMATION));
		}
		return false;
	}

    // shield equipped units should be in front, pike units behind them, ranged units behind them, and regular units behind them
    // havent checked if elves and other units with all ranged weapons are sorted properly, but they should be
    // should be tested beyond small scale where it seems to have worked (25 units tested)

	private List<NPCEntity> listUnitRoles(List<NPCEntity> units) {
		List<NPCEntity> shields = new ArrayList<>();
		List<NPCEntity> pikes = new ArrayList<>();
		List<NPCEntity> ranged = new ArrayList<>();
		List<NPCEntity> regular = new ArrayList<>();

		for (NPCEntity unit : units) {
			if (!(unit instanceof ExtendedINPCEntity)) {
				continue;
			}

			ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) unit).getUnitInfo();
			if (unitInfo.isShieldUnit()) {
				shields.add(unit);
			} else if (unitInfo.isPikeUnit()) {
				pikes.add(unit);
			} else if (unitInfo.isRangedUnit()) {
				ranged.add(unit);
			} else {
				regular.add(unit);
			}
		}

		List<NPCEntity> ordered = new ArrayList<>();
		ordered.addAll(shields);
		ordered.addAll(pikes);
		ordered.addAll(ranged);
		ordered.addAll(regular);
		return ordered;
	}

	private void assignFormationSlots(List<NPCEntity> units, ExtendedUnitFormation formation) {
		List<NPCEntity> ordered = listUnitRoles(units);
		for (int slot = 0; slot < ordered.size(); slot++) {
			if (!(ordered.get(slot) instanceof ExtendedINPCEntity)) {
				continue;
			}
			ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) ordered.get(slot)).getUnitInfo();
			unitInfo.setFormation(formation);
			unitInfo.setFormationSlot(slot);
			unitInfo.setFormationSize(ordered.size());
		}
	}

	@Override
	public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
		ItemStack heldItem = player.getItemInHand(hand);
		if (player.isShiftKeyDown()) {
			if (!world.isClientSide()) {
				AxisAlignedBB area = new AxisAlignedBB(player.blockPosition()).inflate(64);
				List<NPCEntity> units = world.getEntitiesOfClass(NPCEntity.class, area,
					unit -> isValidUnit(unit, heldItem, player, ExtendedUnitOrders.FOLLOW_PLAYER, true));
				for (NPCEntity unit : units) {
					ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) unit).getUnitInfo();
					unitInfo.trySetOrders(ExtendedUnitOrders.FOLLOW_PLAYER);
				}
				heldItem.removeTagKey(FORMATION);
				world.playSound(null, player.blockPosition(), ExtendedSounds.HORN_BLOW.get(), SoundCategory.PLAYERS, 4.0F, 1.0F);
			}
			return ActionResult.sidedSuccess(heldItem, world.isClientSide());
		}
		player.startUsingItem(hand);
		return ActionResult.sidedSuccess(heldItem, world.isClientSide());
	}

	private void openHornSelectRedial(World world) {
		if(world.isClientSide()) {
			ExtendedClientsideSeparatedScreenHandler.openHornModeSelect();
		}
	}

	@Override
    public ActionResultType onItemUseFirst(ItemStack pStack, ItemUseContext context) {
        if(context.getLevel().getBlockState(context.getClickedPos()).getBlock() == ExtendedBlocks.CONQUEST_TABLE.get()) {
        	if(context.getLevel().isClientSide()) {
            	ExtendedClientsideSeparatedScreenHandler.openHornSquadSelect(getSquad(pStack));
        	}
            return ActionResultType.sidedSuccess(context.getLevel().isClientSide());
        }
        return ActionResultType.PASS;
    }

	@Override
	public void appendHoverText(ItemStack pStack, @Nullable World pLevel, List<ITextComponent> pTooltip, ITooltipFlag pFlag) {
		super.appendHoverText(pStack, pLevel, pTooltip, pFlag);
		IFormattableTextComponent formationName = new TranslationTextComponent(
			"gui.lotrextended.horn_of_formation." + getFormation(pStack).name().toLowerCase()
		).withStyle(TextFormatting.WHITE);
		pTooltip.add(1, new TranslationTextComponent("gui.lotrextended.horn_of_formation.type", formationName).withStyle(TextFormatting.WHITE));
		IFormattableTextComponent squadName;
		if(getSquad(pStack)!=null) {
			squadName = new StringTextComponent(getSquad(pStack)).withStyle(TextFormatting.WHITE);
		}else {
			squadName = new TranslationTextComponent("gui.lotrextended.base.unset").withStyle(TextFormatting.GRAY);
		}
		pTooltip.add(2, new TranslationTextComponent("gui.lotrextended.horn_of_formation.squad", squadName).withStyle(TextFormatting.WHITE));
	}

	public static ExtendedUnitFormation getFormation(ItemStack itemStack) {
		if(!itemStack.hasTag() || !itemStack.getTag().contains(FORMATION)) {
			return ExtendedUnitFormation.NONE;
		}
		return ExtendedUnitFormation.getByUnchangingIndex(itemStack.getTag().getInt(FORMATION));
	}

	public static ItemStack setFormation(ItemStack itemStack, ExtendedUnitFormation formation) {
		itemStack.getOrCreateTag().putInt(FORMATION, formation.getUnchangingIndex());
		return itemStack;
	}

	public static @Nullable String getSquad(ItemStack itemStack) {
		if(!itemStack.hasTag() || !itemStack.getTag().contains(SQUAD)) {
			return null;
		}
		return itemStack.getTag().getString(SQUAD);
	}

	public static ItemStack setSquad(ItemStack itemStack, @Nullable String pSquadName) {
		if(pSquadName==null || pSquadName.isEmpty()) {
			itemStack.removeTagKey(SQUAD);
		}else {
			itemStack.getOrCreateTag().putString(SQUAD, pSquadName);
		}
		return itemStack;
	}
}
