package com.github.maximuslotro.lotrextended.api.events.player;

import lotr.common.fac.Faction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
/**
 * Base event for faction-related changes involving a {@link PlayerEntity}.
 *
 * <p>Subclasses of this event may be posted on the client side as well as the server side.
 */
public abstract class ExtendedFactionEvent extends PlayerEvent {
	private final Faction faction;
	/**
	 * Creates a new faction event for the given player and faction.
	 *
	 * @param pPlayer the player associated with this faction event
	 * @param pFaction the primary {@link Faction} involved in this event
	 */
	public ExtendedFactionEvent(PlayerEntity pPlayer, Faction pFaction) {
		super(pPlayer);
		this.faction = pFaction;
	}
	/**
	 * Returns the primary {@link Faction} associated with this event.
	 *
	 * @return the target faction
	 */
	public Faction getFaction() { 
		return faction; 
	}
	/**
	 * Fired when a player's alignment value with a {@link Faction} changes.
	 *
	 * <p>May be posted on the client side when alignment updates are received or applied
	 * locally.
	 */
	public static class ExtendedAlignmentChangedEvent extends ExtendedFactionEvent {
		private final float newValue;
		private final float prevValue;
		private final boolean isPledged;
		/**
		 * Creates a new alignment change event.
		 *
		 * @param pPlayer the player whose alignment changed
		 * @param pFaction the {@link Faction} whose alignment changed
		 * @param newValue the new alignment value after the change
		 * @param prevValue the previous alignment value before the change
		 * @param isPledged {@code true} if the player is currently pledged to {@code pFaction}, {@code false} otherwise
		 */
		public ExtendedAlignmentChangedEvent(PlayerEntity pPlayer, Faction pFaction, float newValue, float prevValue, boolean isPledged) {
			super(pPlayer, pFaction);
			this.newValue = newValue;
			this.prevValue = prevValue;
			this.isPledged = isPledged;
		}
		/**
		 * Returns the player's alignment value prior to this change.
		 *
		 * @return the previous alignment value
		 */
		public float getOldAlignment() { 
			return prevValue; 
		}
		/**
		 * Returns the player's updated alignment value after this change.
		 *
		 * @return the new alignment value
		 */
		public float getNewAlignment() { 
			return newValue; 
		}
		/**
		 * Returns whether the player is pledged to {@link #getFaction()}.
		 *
		 * @return {@code true} if pledged to the faction, {@code false} otherwise
		 */
		public boolean isPledgedToFaction() { 
			return isPledged; 
		}
	}
	/**
	 * Fired when a player's pledged {@link Faction} changes.
	 *
	 * <p>May be posted on the client side when pledge state is synchronized or updated
	 * locally. {@link #getFaction()} and {@link #getNewPledgeFaction()} both return the
	 * newly pledged faction (which may be {@code null} if pledging is cleared/revoked).
	 */
	public static class ExtendedPledgeChangeEvent extends ExtendedFactionEvent {
		private final Faction oldFaction;
		private final float newFactionAlignment;
		/**
		 * Creates a new pledge change event.
		 *
		 * @param pPlayer the player whose pledge changed
		 * @param newFaction the newly pledged {@link Faction}, or {@code null} if none
		 * @param newFactionAlignment the player's current alignment with {@code newFaction}
		 * @param oldFaction the previously pledged {@link Faction}, or {@code null} if none
		 */
		public ExtendedPledgeChangeEvent(PlayerEntity pPlayer, Faction newFaction, float newFactionAlignment, Faction oldFaction) {
			super(pPlayer, newFaction);
			this.oldFaction = oldFaction;
			this.newFactionAlignment = newFactionAlignment;
		}
		/**
		 * Returns the newly pledged {@link Faction}, matching {@link #getFaction()}.
		 *
		 * @return the new pledge faction, or {@code null} if no faction is pledged
		 */
		public Faction getNewPledgeFaction() { 
			return this.getFaction(); 
		}
		/**
		 * Returns the previously pledged {@link Faction}.
		 *
		 * @return the old pledge faction, or {@code null} if the player was not previously pledged
		 */
		public Faction getOldPledgeFaction() { 
			return oldFaction;
		}
		/**
		 * Returns the player's alignment value with {@link #getNewPledgeFaction()}.
		 *
		 * @return the alignment with the new pledge faction
		 */
		public float getNewFactionAlignment() { 
			return newFactionAlignment; 
		}
	}
}