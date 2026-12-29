package lotr.common.entity.npc;

import lotr.common.LOTRMod;
import lotr.common.data.LOTRLevelData;
import lotr.common.fac.AlignmentPredicates;
import net.minecraft.entity.player.PlayerEntity;
/**
 * Base interface for interactable NPC entities providing access to the underlying {@link NPCEntity}
 * and helper checks for player friendliness and faction alignment.
 */
public interface ExtendedIInteractableEntity{
	/**
	 * Temporary getter for retrieving the underlying NPC instance without requiring explicit
	 * getters in all implementing classes. Replace with an {@code ExtendedNPCEntity} implementation
	 * when migrating to the new NPC class.
	 *
	 * @return The {@link NPCEntity} instance for this entity.
	 */
	default NPCEntity getNPC() {
		return (NPCEntity) this;
	}
	/**
	 * Checks if this NPC is friendly toward the given player by verifying it has no active
	 * sided attack target.
	 *
	 * @param player The player to check friendliness against.
	 * @return {@code true} if the NPC has no active attack target, {@code false} otherwise.
	 */
	default boolean isFriendly(PlayerEntity player) {
		return !LOTRMod.PROXY.getSidedAttackTarget(getNPC()).isPresent();
	}
	/**
	 * Checks if the specified NPC is friendly toward the given player by verifying it has no
	 * active sided attack target.
	 *
	 * @param player The player to check friendliness against.
	 * @param entity The NPC entity to check.
	 * @return {@code true} if the entity has no active attack target, {@code false} otherwise.
	 */
	default boolean isFriendly(PlayerEntity player, NPCEntity entity) {
		return !LOTRMod.PROXY.getSidedAttackTarget(entity).isPresent();
	}
	/**
	 * Checks if the player meets or exceeds the required alignment level with this NPC's faction.
	 *
	 * @param player The player whose faction alignment is checked.
	 * @param level The minimum required alignment level (inclusive).
	 * @return {@code true} if the player's alignment is greater than or equal to {@code level},
	 *         {@code false} otherwise.
	 */
	default boolean isAlignedWithLevel(PlayerEntity player, float level) {
		return LOTRLevelData.getSidedData(player).getAlignmentData().hasAlignment(getNPC().getFaction(), AlignmentPredicates.greaterThanOrEqual(level));
	}
	/**
	 * Checks if this NPC is friendly toward the player and the player meets or exceeds the required faction alignment level.
	 *
	 * @param player The player to check.
	 * @param level The minimum required alignment level (inclusive).
	 * @return {@code true} if the NPC is friendly and the player meets the alignment requirement,
	 *         {@code false} otherwise.
	 */
	default boolean isFriendlyAndAlignedWithLevel(PlayerEntity player, float level) {
		return isFriendly(player, getNPC()) && isAlignedWithLevel(player, level);
	}
}