package com.github.maximuslotro.lotrrextended.common.eventhandlers;

import lotr.common.entity.npc.NPCEntity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.Hand;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import com.github.maximuslotro.lotrrextended.common.config.ExtendedServerConfig;
import com.github.maximuslotro.lotrrextended.common.modifiers.ExtendedModifier;
import com.github.maximuslotro.lotrrextended.common.modifiers.ExtendedModifierType;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedModifierUtils;

public class ExtendedServerModifierEventHandlers {

	@SubscribeEvent
	public static void onLivingHurt$Extended(LivingHurtEvent event) {
		if (event.getSource() == null || event.getSource().getEntity() == null) {
			return;
		}

		Entity source = event.getSource().getEntity();
		if (!(source instanceof LivingEntity)) {
			return;
		}

		ItemStack weapon = ((LivingEntity) source).getMainHandItem();
		LivingEntity target = event.getEntityLiving();
		ExtendedModifier modifier = ExtendedModifierUtils.getModifierByTypeSafe(weapon, ExtendedModifierType.BANE);

		if(!weapon.isEmpty() && !modifier.isUnknown() && ExtendedModifierUtils.isBaneEffectiveAgainst(modifier, target)) {
			// only increase damage if > 0 (prevents damage going through shields)
			if (event.getAmount() > 0F) {
				event.setAmount(event.getAmount() + modifier.getModifierEffect());
			}
		}
	}

	@SubscribeEvent
	public static void onLivingDeath$Extended(LivingDeathEvent event) {
		if (event.getEntityLiving() instanceof NPCEntity && !event.getEntityLiving().level.isClientSide()) {
			// Check for invalid and null death sources (null instanceof LivingEntity)==false
			if (!(event.getSource().getEntity() instanceof LivingEntity)) { // Reworked logic to catch NPE
				return;
			}
			// check the weapon that was used
			LivingEntity source = (LivingEntity) event.getSource().getEntity();
			ItemStack weapon = source.getItemInHand(Hand.MAIN_HAND);
			if (source instanceof PlayerEntity) {
				ExtendedModifierUtils.incrementBaneProgress(weapon, event.getEntity(), (PlayerEntity) source);
			} else {
				// Allow non-player entities to also obtain banes
				ExtendedModifierUtils.incrementBaneProgress(weapon, event.getEntity(), null);
			}
		}else if (event.getEntityLiving() instanceof PlayerEntity && !event.getEntityLiving().level.isClientSide()) {
			if (event.getSource().getEntity() instanceof LivingEntity) {
				if(!ExtendedModifierUtils.getModifierByTypeSafe(((LivingEntity)event.getSource().getEntity()).getMainHandItem(), ExtendedModifierType.HEADHUNTING).isUnknown()) {
					ItemStack head = new ItemStack(Items.PLAYER_HEAD);
					head.getOrCreateTag().put("SkullOwner", NBTUtil.writeGameProfile(new CompoundNBT(), ((PlayerEntity)event.getEntityLiving()).getGameProfile()));
					event.getEntityLiving().spawnAtLocation(head);
				}
			}
		}
	}

	@SubscribeEvent
	public static void onBreakSpeed$Extended(BreakSpeed event) {
		float currentOtherModModifiableSpeed = event.getNewSpeed();
		float f = event.getPlayer().inventory.getDestroySpeed(event.getState());
		float modifierSpeed = ExtendedModifierUtils.getEnchantmentLevelFloat(Enchantments.BLOCK_EFFICIENCY, event.getPlayer());
		if (f > 1.0f && modifierSpeed!=0) {
			currentOtherModModifiableSpeed *= modifierSpeed;
		}
		event.setNewSpeed(currentOtherModModifiableSpeed);
	}

	@SubscribeEvent
	public static void handleEntityUpdate$Extended(LivingUpdateEvent pEvent) {
		if(pEvent.getEntity() instanceof ServerPlayerEntity && pEvent.getEntity().tickCount%20 ==0) {
			ServerPlayerEntity player = (ServerPlayerEntity)pEvent.getEntity();
			PlayerInventory inventory = player.inventory;
			boolean inventoryChanged = false;
			for(int slotIndex=0; slotIndex < inventory.getContainerSize(); slotIndex++) {
				ItemStack stack = inventory.getItem(slotIndex);
				if(stack.isDamageableItem() && handleItemModifiers(stack, player)) { 
					inventoryChanged = true;

				}
			}
			ItemStack carried = inventory.getCarried();
			if(carried.isDamageableItem() && handleItemModifiers(carried, player)) {
				player.broadcastCarriedItem();
			}
			if (inventoryChanged && player.containerMenu != null) {
				player.containerMenu.broadcastChanges();
			}
		}
	}

	private static boolean handleItemModifiers(ItemStack pStack, ServerPlayerEntity player) {
		boolean modified = false;
		if (ExtendedServerConfig.enableExtendedModifiers.get()) {
			if (!ExtendedModifierUtils.hasRandomModifiers(pStack)) {
				ExtendedModifierUtils.generateItemModifiersTagged(player.getRandom(), pStack, false, false);
				modified = true;
			}
		} else if (!ExtendedServerConfig.enableExtendedModifiers.get() && ExtendedServerConfig.removeExtendedModifiers.get()) {
			if (ExtendedModifierUtils.hasModifiers(pStack) || ExtendedModifierUtils.hasRandomModifiers(pStack)) {
				ExtendedModifierUtils.clearModifiers(pStack);
				ExtendedModifierUtils.removeModifierAddedTag(pStack);
				modified = true;
			}
		}

		if (!ExtendedServerConfig.enableVanillaEnchanting.get() && ExtendedServerConfig.removeVanillaEnchanting.get()) {
			if (pStack.isEnchanted()) {
				ExtendedModifierUtils.clearEnchantments(pStack);
				modified = true;
			}
		}
		return modified;
	}

	@SubscribeEvent
	public static void handleItemAttributeChanges$Extended(ItemAttributeModifierEvent pEvent) {
		ExtendedModifierUtils.processItemAttributes(pEvent);
	}
}
