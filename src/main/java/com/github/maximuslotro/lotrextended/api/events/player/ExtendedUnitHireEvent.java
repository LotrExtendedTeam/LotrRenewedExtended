package com.github.maximuslotro.lotrextended.api.events.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.event.entity.player.PlayerEvent;
/**
 * Event fired when a player hires a unit through a captain entity.
 * Contains details about the hiring transaction, including the entities involved,
 * whether the unit was purchased under a faction pledge, the coin cost, and the
 * player's alignment at the time of hiring.
 */
public class ExtendedUnitHireEvent extends PlayerEvent {
	private final Entity captainEntity;
	private final Entity unitEntity;
	private final boolean pledgedBuy;
	private final int coinCost;
	private final int hiringAlignment;
	/**
	 * Constructs a new {@code ExtendedUnitHireEvent}.
	 *
	 * @param pPlayer          the player hiring the unit
	 * @param pCaptainEntity   the captain entity facilitating the hire
	 * @param pUnitEntity      the unit entity being hired
	 * @param pPledgedBuy      {@code true} if the unit was hired using a faction pledge discount, {@code false} otherwise
	 * @param pCoinCost        the final coin cost paid for the unit
	 * @param pHiringAlignment the player's faction alignment at the time of hiring
	 */
	public ExtendedUnitHireEvent(PlayerEntity pPlayer, Entity pCaptainEntity, Entity pUnitEntity, boolean pPledgedBuy, int pCoinCost, int pHiringAlignment) {
		super(pPlayer);
		this.captainEntity = pCaptainEntity;
		this.unitEntity = pUnitEntity;
		this.pledgedBuy = pPledgedBuy;
		this.coinCost = pCoinCost;
		this.hiringAlignment = pHiringAlignment;
	}
	/**
	 * Gets the captain entity from which the unit was hired.
	 *
	 * @return the captain entity
	 */
	public Entity getCaptainEntity() {
		return captainEntity;
	}
	/**
	 * Gets the unit entity that was hired.
	 *
	 * @return the hired unit entity
	 */
	public Entity getUnitEntity() {
		return unitEntity;
	}
	/**
	 * Checks whether the unit was purchased under a faction pledge.
	 *
	 * @return {@code true} if hired with a faction pledge, {@code false} otherwise
	 */
	public boolean isPledgedBuy() {
		return pledgedBuy;
	}
	/**
	 * Gets the coin cost paid to hire the unit.
	 *
	 * @return the coin cost
	 */
	public int getCoinCost() {
		return coinCost;
	}
	/**
	 * Gets the player's faction alignment value when hiring the unit.
	 *
	 * @return the hiring alignment
	 */
	public int getHiringAlignment() {
		return hiringAlignment;
	}
}