package com.github.maximuslotro.lotrrextended.common.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.github.maximuslotro.lotrextended.api.items.ExtendedICoinItem;
import com.github.maximuslotro.lotrextended.api.registries.ExtendedCoinRegistry;

import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ExtendedCoinUtils {
	/**
	 * Returns the base currency value of a single unit of the given {@link Item}.
	 *
	 * @param item the item to query
	 * @return the single-coin value if {@code item} is a registered {@link ExtendedICoinItem}, or {@code 0} otherwise
	 */
	public static int getValueFromItem(Item item) {
		if(item instanceof ExtendedICoinItem && isRegisteredCoinItem(item)) {
			return Math.max(0, ((ExtendedICoinItem) item).getCoinValue());
		}
		return 0;
	}
	/**
	 * Calculates the total currency value of a single {@link ItemStack}.
	 *
	 * @param stack the stack to evaluate
	 * @return the unit coin value multiplied by {@link ItemStack#getCount()}, or {@code 0} if not a valid coin
	 */
	public static int value(ItemStack stack) {
		if(!isValidCoin(stack)) {
			return 0;
		}
		return getValueFromItem(stack.getItem()) * stack.getCount();
	}
	/**
	 * Checks whether the given {@link ItemStack} represents a valid, registered coin.
	 *
	 * @param stack the stack to inspect
	 * @return {@code true} if {@code stack} is non-empty and matches a registered coin item and tag;
	 *         {@code false} otherwise
	 */
	public static boolean isValidCoin(ItemStack stack) {
		if(stack == null || stack.isEmpty()) {
			return false;
		}
		for(Item registeredCoin : ExtendedCoinRegistry.getAllRegisteredCoins()) {
			if(ExtendedItemStackUtils.isSameItemStackItemAndTag(stack, registeredCoin)) {
				return true;
			}
		}
		return false;
	}
	/**
	 * Checks whether the given {@link Item} reference is present in {@link ExtendedCoinRegistry}.
	 *
	 * @param item the item to check
	 * @return {@code true} if {@code item} is registered in {@link ExtendedCoinRegistry}, {@code false} otherwise
	 */
	private static boolean isRegisteredCoinItem(Item item) {
		if(item == null) {
			return false;
		}
		for(Item registeredCoin : ExtendedCoinRegistry.getAllRegisteredCoins()) {
			if(registeredCoin == item) {
				return true;
			}
		}
		return false;
	}
	/**
	 * Calculates the total currency value of all valid coins in an {@link IInventory}.
	 *
	 * <p>Safe to invoke on both the logical client and server.
	 *
	 * @param inventory the inventory instance to inspect
	 * @return the total coin value contained in {@code inventory}
	 */
	public static int totalValueInInventory(IInventory inventory) {
		int totalValue = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			totalValue += value(inventory.getItem(i));
		}
		return totalValue;
	}
	/**
	 * Counts the total quantity of each registered coin denomination held in a {@link IInventory}.
	 *
	 * @param inventory the player inventory to count from
	 * @return an ordered map of registered coin {@link Item}s (ascending by value) to their total item counts
	 */
	private static Map<Item, Integer> totalOfEachDenomination(IInventory inventory) {
		Map<Item, Integer> denominations = new LinkedHashMap<>();
		for(Item coinItem : ExtendedCoinRegistry.getCoinsAscending()) {
			denominations.put(coinItem, 0);
		}
		for(int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if(isValidCoin(stack)) {
				Item coinItem = stack.getItem();
				denominations.merge(coinItem, stack.getCount(), Integer::sum);
			}
		}
		return denominations;
	}
	/**
	 * Converts a numeric change amount into registered coins (largest denominations first)
	 * and grants them to the player.
	 *
	 * @param player the player receiving change
	 * @param change the currency value to return as change
	 */
	private static void makeChange(PlayerEntity player, int change) {
		if(change <= 0) {
			return;
		}
		for(ItemStack changeStack : convertAmountIntoCoins(change)) {
			givePlayerCoins(player, changeStack.getItem(), changeStack.getCount());
		}
	}
	/**
	 * Adds the specified quantity of a coin item to the player's inventory, spawning
	 * {@link ItemEntity} drops at the player's position for any overflow stacks.
	 *
	 * @param player   the player receiving the coins
	 * @param coinItem the coin item to grant
	 * @param amount   the number of individual coins to give
	 */
	private static void givePlayerCoins(PlayerEntity player, Item coinItem, int amount) {
		if(coinItem == null || amount <= 0) {
			return;
		}
		List<ItemStack> stacks = new ArrayList<>();
		int remaining = amount;
		while(remaining > 0) {
			int stackSize = Math.min(remaining, coinItem.getMaxStackSize());
			stacks.add(new ItemStack(coinItem, stackSize));
			remaining -= stackSize;
		}

		for(ItemStack stack : stacks) {
			if(!player.inventory.add(stack)) {
				if(player instanceof ServerPlayerEntity) {
					((ServerPlayerEntity) player).refreshContainer(player.inventoryMenu);
				}
				ItemEntity itemEntity = new ItemEntity(player.level, player.getX(), player.getY(), player.getZ(), stack);
				player.level.addFreshEntity(itemEntity);
			}
		}
	}
	/**
	 * Removes a specific quantity of a single coin item from the player's inventory across
	 * one or more matching slots, synchronizing the container if on the server.
	 *
	 * @param player   the player whose inventory is modified
	 * @param coinItem the coin item to remove
	 * @param amount   the exact number of items to remove
	 * @return {@code true} if the full {@code amount} was removed; {@code false} if insufficient coins existed
	 */
	private static boolean removeCoinsByDenomination(PlayerEntity player, Item coinItem, int amount) {
		int remaining = amount;
		while(remaining > 0) {
			int stackSize = Math.min(remaining, 64);
			ItemStack targetStack = new ItemStack(coinItem, 1);
			int slotToRemoveFrom = -1;

			for(int i = 0; i < player.inventory.getContainerSize(); ++i) {
				ItemStack slotStack = player.inventory.getItem(i);
				if(!slotStack.isEmpty() && ExtendedItemStackUtils.isSameItemStackItemAndTag(targetStack, slotStack)) {
					slotToRemoveFrom = i;
					break;
				}
			}

			if(slotToRemoveFrom > -1) {
				ItemStack removedStack = player.inventory.removeItem(slotToRemoveFrom, stackSize);
				remaining -= removedStack.getCount();
				if(player instanceof ServerPlayerEntity) {
					((ServerPlayerEntity) player).refreshContainer(player.inventoryMenu);
				}
			} else {
				return false; // error case
			}
		}

		return true;
	}
	/**
	 * Deducts {@code amount} in currency value from {@code inventory}, preferring payment
	 * from a single denomination first and combining denominations if necessary.
	 *
	 * <p>If a higher-value coin must be broken to cover the remaining cost, the exact
	 * difference is returned to {@code player} via {@link #makeChange(PlayerEntity, int)}.
	 *
	 * @param player    the player paying the coins and receiving any change
	 * @param inventory the player's inventory from which coins are deducted
	 * @param amount    the total currency value to remove
	 * @return {@code true} if the player had sufficient funds and the deduction succeeded;
	 *         {@code false} if the player could not afford {@code amount} or removal failed
	 */
	public static boolean removeCoins(PlayerEntity player, PlayerInventory inventory, int amount) {
		if(amount <= 0) {
			return true;
		}
		if(totalValueInInventory(inventory) < amount) {
			return false;
		}
		Map<Item, Integer> denominations = totalOfEachDenomination(inventory);
		List<Item> ascendingCoins = ExtendedCoinRegistry.getCoinsAscending();

		// Attempt to pay directly from a single denomination first (smallest first)
		for(Item coinItem : ascendingCoins) {
			int unitValue = getValueFromItem(coinItem);
			int quantity = denominations.getOrDefault(coinItem, 0);
			if(unitValue <= 0 || quantity <= 0) {
				continue;
			}

			if(unitValue * quantity >= amount) {
				int coinsToConsume = (amount + unitValue - 1) / unitValue;
				int change = (coinsToConsume * unitValue) - amount;
				if(!removeCoinsByDenomination(player, coinItem, coinsToConsume)) {
					return false;
				}
				makeChange(player, change);
				return true;
			}
		}

		// Otherwise combine denominations up to the target amount
		int amountLeft = amount;
		for(Item coinItem : ascendingCoins) {
			if(amountLeft <= 0) {
				break;
			}
			int unitValue = getValueFromItem(coinItem);
			int quantity = denominations.getOrDefault(coinItem, 0);
			if(unitValue <= 0 || quantity <= 0) {
				continue;
			}

			int maxValueFromCoin = unitValue * quantity;
			if(maxValueFromCoin <= amountLeft) {
				if(!removeCoinsByDenomination(player, coinItem, quantity)) {
					return false;
				}
				amountLeft -= maxValueFromCoin;
			} else {
				int coinsToConsume = (amountLeft + unitValue - 1) / unitValue;
				int change = (coinsToConsume * unitValue) - amountLeft;
				if(!removeCoinsByDenomination(player, coinItem, coinsToConsume)) {
					return false;
				}
				makeChange(player, change);
				amountLeft = 0;
			}
		}

		return amountLeft == 0;
	}
	/**
	 * Breaks a numeric currency value down into a list of {@link ItemStack}s using
	 * registered denominations ordered from highest value to lowest value.
	 *
	 * @param amount the total currency value to convert
	 * @return a {@link List} of {@link ItemStack}s representing the converted coins,
	 *         or an empty list if {@code amount <= 0}
	 */
	public static List<ItemStack> convertAmountIntoCoins(final int amount) {
		if(amount <= 0) {
			return Collections.emptyList();
		}
		List<ItemStack> itemsToGive = new ArrayList<>();
		int remaining = amount;
		for(Item coinItem : ExtendedCoinRegistry.getCoinsDescending()) {
			int unitValue = getValueFromItem(coinItem);
			if (unitValue <= 0) {
				continue;
			}
			int count = remaining / unitValue;
			if(count > 0) {
				itemsToGive.add(new ItemStack(coinItem, count));
				remaining -= count * unitValue;
			}
		}

		return itemsToGive;
	}
}