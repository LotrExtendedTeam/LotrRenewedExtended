package com.github.maximuslotro.lotrextended.api.items;

/**
 * Represents an item that functions as a currency coin within the coin system.
 *
 * <p>Implement this interface on custom coin items so coin pouches, trade logic, or
 * add-ons can recognize and value them uniformly without hardcoding specific item
 * instances.
 */
public interface ExtendedICoinItem {
	/**
	 * Returns the base currency value of a single coin represented by this item.
	 *
	 * @return the coin's monetary value in base coin units
	 */
	int getCoinValue();
}