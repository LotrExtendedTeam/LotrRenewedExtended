package lotr.common.entity.npc;

import lotr.common.util.ExtendedTraderHelper;
import net.minecraft.entity.player.PlayerEntity;
/**
 * Represents a trader NPC entity that supports coin exchange interactions subject to
 * friendliness and faction alignment checks.
 */
public interface ExtendedITraderEntity extends ExtendedIInteractableEntity {
	/**
	 * Opens the coin exchange interface for the given player.
	 *
	 * @param player The player to open the coin exchange for.
	 */
	default void openCoinExchange(PlayerEntity player) {
		ExtendedTraderHelper.openCoinExchange(getNPC(), player);
	};
	/**
	 * Checks if the given player can exchange coins with this trader, handling friendly
	 * and alignment checks at a minimum alignment level of {@code 0}.
	 *
	 * @param player The player to check.
	 * @return {@code true} if the player can exchange coins, {@code false} otherwise.
	 */
	default boolean canExchangeCoinsWithPlayer(PlayerEntity player) {
		return isFriendlyAndAlignedWithLevel(player, 0);
	}
}