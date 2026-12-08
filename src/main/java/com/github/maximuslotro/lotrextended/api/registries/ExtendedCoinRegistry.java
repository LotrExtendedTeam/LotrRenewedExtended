package com.github.maximuslotro.lotrextended.api.registries;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import com.github.maximuslotro.lotrextended.api.items.ExtendedICoinItem;
import com.github.maximuslotro.lotrrextended.common.utils.ExtendedCoinUtils;

import net.minecraft.item.Item;

/**
 * Registry of coin {@link Item}s implementing {@link ExtendedICoinItem}.
 *
 * <p>All coins register here so {@link ExtendedCoinUtils} can run operations across any set of denominations without hardcoding.
 */
public final class ExtendedCoinRegistry {
	private static final List<Item> REGISTERED_COINS = new CopyOnWriteArrayList<>();
	/**
	 * Registers a coin item if it implements {@link ExtendedICoinItem} and has a positive value.
	 *
	 * @param coinItem the item implementing {@link ExtendedICoinItem}
	 * @param <T>      the item type
	 * @return the registered item for chaining
	 * @throws IllegalArgumentException if the item does not implement {@link ExtendedICoinItem} or has value &lt;= 0
	 */
	public static <T extends Item> T register(T coinItem) {
		Objects.requireNonNull(coinItem, "coinItem must not be null");
		if (!(coinItem instanceof ExtendedICoinItem)) {
			throw new IllegalArgumentException("Item " + coinItem.getRegistryName() + " must implement ExtendedICoinItem");
		}
		int value = ((ExtendedICoinItem) coinItem).getCoinValue();
		if (value <= 0) {
			throw new IllegalArgumentException("Coin value must be greater than 0, got " + value + " for " + coinItem.getRegistryName());
		}
		if (!REGISTERED_COINS.contains(coinItem)) {
			REGISTERED_COINS.add(coinItem);
		}
		return coinItem;
	}
	/**
	 * Returns all valid registered coin items sorted in ascending order by
	 * {@link ExtendedICoinItem#getCoinValue()}.
	 *
	 * @return a list of registered coin {@link Item}s ordered from lowest value to highest value
	 */
	public static List<Item> getCoinsAscending() {
		return REGISTERED_COINS.stream()
				.filter(item -> item instanceof ExtendedICoinItem && ((ExtendedICoinItem) item).getCoinValue() > 0)
				.sorted(Comparator.comparingInt(item -> ((ExtendedICoinItem) item).getCoinValue()))
				.collect(Collectors.toList());
	}
	/**
	 * Returns all valid registered coin items sorted in descending order by
	 * {@link ExtendedICoinItem#getCoinValue()}.
	 *
	 * @return a list of registered coin {@link Item}s ordered from highest value to lowest value
	 */
	public static List<Item> getCoinsDescending() {
		return REGISTERED_COINS.stream()
				.filter(item -> item instanceof ExtendedICoinItem && ((ExtendedICoinItem) item).getCoinValue() > 0)
				.sorted(Comparator.comparingInt((Item item) -> ((ExtendedICoinItem) item).getCoinValue()).reversed())
				.collect(Collectors.toList());
	}
	/**
	 * Returns an unmodifiable view of all registered coin items in their original registration order.
	 *
	 * @return an unmodifiable {@link List} of registered coin {@link Item}s
	 */
	public static List<Item> getAllRegisteredCoins() {
		return Collections.unmodifiableList(REGISTERED_COINS);
	}
}