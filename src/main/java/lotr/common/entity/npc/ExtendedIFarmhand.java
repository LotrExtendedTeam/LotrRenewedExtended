package lotr.common.entity.npc;

import com.github.maximuslotro.lotrrextended.common.entity.ai.goal.farming.ExtendedFarmingGoalHolder;
/**
 * Represents an NPC entity capable of performing farming tasks via a managed set of farming AI goals.
 */
public interface ExtendedIFarmhand {
	/**
	 * Gets the holder managing this farmhand's farming AI goals and state.
	 *
	 * @return The {@link ExtendedFarmingGoalHolder} instance for this farmhand.
	 */
	ExtendedFarmingGoalHolder getFarmingGoals();
}
