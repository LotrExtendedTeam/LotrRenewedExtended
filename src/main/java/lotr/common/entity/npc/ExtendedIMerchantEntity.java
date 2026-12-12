package lotr.common.entity.npc;

import java.util.Optional;
import java.util.UUID;

import lotr.common.entity.npc.data.ExtendedNpcTraderInfoHolder;
import lotr.common.util.ExtendedTraderHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
/**
 * Represents a merchant NPC entity that extends trader capabilities with trade menus,
 * trader profile lookups, and optional departure dialogue + escort creation.
 */
public interface ExtendedIMerchantEntity extends ExtendedITraderEntity {
	/**
	 * Opens the trade menu for the given player.
	 *
	 * @param player The player to open the trade menu for.
	 */
	default void openTradeMenu(PlayerEntity player) {
		ExtendedTraderHelper.openTradeMenu(getNPC(), player);
	}
	/**
	 * Gets the trader's profile identifier.
	 *
	 * @return A {@link ResourceLocation} representing the trader's profile ID.
	 */
	ResourceLocation getTraderProfileId();
	/**
	 * Gets the departure dialogue line spoken by the merchant when leaving or ending an interaction.
	 *
	 * @return The departure line, or an empty string if none is defined.
	 */
	default String getDepartureLine() {
		return "";
	}
	/**
	 * Creates an escort NPC associated with this merchant.
	 *
	 * @return The created escort {@link NPCEntity}, or {@code null} if this merchant has no escort.
	 */
	default NPCEntity createEscort() {
		return null;
	}
	/**
	 * Retrieves trader data.
	 * <p><b>Server only:</b> This method should only be called on the server side.</p>
	 * Unless calling method {@code getTradingAlignmentRequiredDualSided}
	 *
	 * @return The trader's data holder.
	 */
	default ExtendedNpcTraderInfoHolder getTraderData() {
		return ((ExtendedINPCEntity)this).getTraderInfo();
	}
	/**
	 * Checks if the given player can trade with this trader, handles friendly and alignment checks.
	 *
	 * @param player The player to check.
	 * @return True if the player can trade, false otherwise.
	 */
	default boolean canTradeWithPlayer(PlayerEntity player) {
		return isFriendlyAndAlignedWithLevel(player, getTraderData().getTradingAlignmentRequiredDualSided());
	}
	default boolean canTradeWithPlayerInterracting(PlayerEntity pPlayer){
		return !getPlayerInteractingWith().isPresent() || getPlayerInteractingWith().get().equals(pPlayer.getUUID());
	}
	default boolean isInteractingWithPlayer(PlayerEntity pPlayer){
		return getPlayerInteractingWith().isPresent() && getPlayerInteractingWith().get().equals(pPlayer.getUUID());
	}
	/**
	 * Gets the UUID of the player currently interacting with the trader, if any.
	 *
	 * @return An Optional containing the UUID of the interacting player, or empty if none.
	 */
	@Deprecated
	Optional<UUID> getPlayerInteractingWith();
	/**
	 * Updates the currently interacting player by UUID. Can be null
	 *
	 * @param uuid The UUID of the player interacting with the trader.
	 */
	@Deprecated
	void setPlayerInteractingWith(UUID uuid);
}