package com.github.maximuslotro.lotrrextended.common.item;

import com.github.maximuslotro.lotrextended.api.items.ExtendedICoinItem;

import net.minecraft.item.Item;

/**
 * Default internal implementation of {@link ExtendedICoinItem} used by Renewed Extended.
 *
 * <p><strong>Note for add-on developers:</strong> Do not extend or instantiate this class
 * directly. To ensure future compatibility across mod updates, create your own {@link Item}
 * subclass and implement {@link ExtendedICoinItem} directly instead.
 */
public class ExtendedCoinItem extends Item implements ExtendedICoinItem {
	private final int value;
	/**
	 * Constructs a new coin item with a fixed base currency value.
	 *
	 * @param pProperties The item properties
	 * @param pValue      The monetary value of a single coin in base coin units
	 */
	public ExtendedCoinItem(Properties pProperties, int pValue) {
		super(pProperties);
		this.value = pValue;
	}

	@Override
	public int getCoinValue() {
		return value;
	}

}
