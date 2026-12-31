package com.github.maximuslotro.lotrrextended.common.inventory.container;

import com.github.maximuslotro.lotrrextended.common.init.ExtendedContainerTypes;

import lotr.common.inv.OpenPouchContainer;
import lotr.common.inv.PouchContainer;
import lotr.common.inv.PouchInventory;
import lotr.common.inv.PouchSlot;
import lotr.common.item.PouchItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.ITextComponent;

/**
 * A chest menu which also shows the contents of the player's held pouch, ported from the 1.7.10 mod.
 *
 * <p>As in 1.7.10 the pouch sits between the chest and the player's inventory, but without the empty space that version
 * leaves below smaller pouches.</p>
 *
 * <p>This extends {@link ChestContainer} because chests count their viewers by looking for that class; with any other
 * container the lid would shut (and trapped chests would lose power) while the menu is still open.</p>
 *
 * <p>Slot order: chest, player inventory, hotbar, pouch.</p>
 */
public class ExtendedChestPouchContainer extends ChestContainer implements OpenPouchContainer {
	private static final int POUCH_LABEL_HEIGHT = 13;
	private static final int PLAYER_SLOTS = 36;

	private final PlayerInventory playerInv;
	private final int pouchInvSlot;
	private final ItemStack pouchItem;
	private final PouchInventory pouchInventory;
	private final int chestSize;

	public static void writeContainerInitData(PacketBuffer extraData, int chestRows, int pouchInvSlot) {
		extraData.writeVarInt(chestRows);
		extraData.writeVarInt(pouchInvSlot);
	}

	/** Client constructor. */
	public ExtendedChestPouchContainer(int containerId, PlayerInventory playerInv, PacketBuffer extraData) {
		this(containerId, playerInv, new Inventory(extraData.readVarInt() * 9), extraData.readVarInt());
	}

	public ExtendedChestPouchContainer(int containerId, PlayerInventory playerInv, IInventory chest, int pouchInvSlot) {
		super(ExtendedContainerTypes.CHEST_POUCH.get(), containerId, playerInv, chest, chest.getContainerSize() / 9);
		this.playerInv = playerInv;
		this.pouchInvSlot = pouchInvSlot;
		this.chestSize = chest.getContainerSize();
		this.pouchItem = playerInv.getItem(pouchInvSlot);
		this.pouchInventory = PouchInventory.worldSidedInventory(this.pouchItem, playerInv.player.level);
		if (!playerInv.player.level.isClientSide) {
			PouchItem.setPickedUpNewItems(this.pouchItem, false);
		}

		this.movePlayerSlotsDown();
		int pouchY = 31 + this.getChestRows() * 18;
		for (int i = 0; i < this.pouchInventory.getContainerSize(); ++i) {
			this.addSlot(new PouchSlot(this.pouchInventory, i, 8 + (i % 9) * 18, pouchY + (i / 9) * 18));
		}
	}

	/** Slot positions are final, so the player slots added by {@link ChestContainer} have to be replaced. */
	private void movePlayerSlotsDown() {
		for (int i = this.chestSize; i < this.chestSize + PLAYER_SLOTS; ++i) {
			Slot old = this.slots.get(i);
			Slot moved = new Slot(old.container, old.getSlotIndex(), old.x, old.y + this.getPouchSectionHeight());
			moved.index = i;
			this.slots.set(i, moved);
		}
	}

	public int getChestRows() {
		return this.chestSize / 9;
	}

	public int getPouchRows() {
		return this.getPouchCapacity() / 9;
	}

	/** The height of the pouch's label and slots, which is how far they push the player's inventory down. */
	public int getPouchSectionHeight() {
		return POUCH_LABEL_HEIGHT + this.getPouchRows() * 18;
	}

	public ITextComponent getPouchDisplayName() {
		return this.pouchItem.getHoverName();
	}

	@Override
	public boolean isOpenPouch(ItemStack stack) {
		return this.playerInv.getItem(this.pouchInvSlot) == stack;
	}

	@Override
	public int getPouchCapacity() {
		return this.pouchInventory.getContainerSize();
	}

	@Override
	public PouchInventory getPouchInventory() {
		return this.pouchInventory;
	}

	@Override
	public void reloadPouchFromPickup() {
		this.pouchInventory.reloadFromItemNBT();
		PouchItem.setPickedUpNewItems(this.pouchItem, false);
		this.broadcastChanges();
	}

	@Override
	public boolean stillValid(PlayerEntity player) {
		return super.stillValid(player) && player.inventory.getItem(this.pouchInvSlot) == this.pouchItem;
	}

	/** Stops the open pouch itself from being moved, as {@link PouchContainer} does. */
	@Override
	public ItemStack clicked(int slotId, int dragType, ClickType clickType, PlayerEntity player) {
		if (PouchContainer.isCurrentPouchSlot(this, slotId, player, this.pouchInvSlot)
				|| clickType == ClickType.SWAP && dragType == this.pouchInvSlot) {
			return ItemStack.EMPTY;
		}
		return super.clicked(slotId, dragType, clickType, player);
	}

	/**
	 * As in 1.7.10, shift-clicking moves items from the chest to the pouch, and from the pouch or the player's inventory
	 * to the chest.
	 */
	@Override
	public ItemStack quickMoveStack(PlayerEntity player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (index < this.chestSize) {
			this.moveItemStackTo(stack, this.chestSize + PLAYER_SLOTS, this.slots.size(), true);
		} else {
			this.moveItemStackTo(stack, 0, this.chestSize, false);
		}

		if (stack.getCount() == original.getCount()) {
			return ItemStack.EMPTY;
		}

		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return original;
	}

	@Override
	public void removed(PlayerEntity player) {
		super.removed(player);
		// The stack turns into air if the pouch was lost while open, see MixinPouchContainer
		if (this.pouchItem.getItem() instanceof PouchItem) {
			player.level.playSound(null, player.getX(), player.getY(), player.getZ(), ((PouchItem) this.pouchItem.getItem()).getCloseSound(), SoundCategory.PLAYERS, 1.0F, 1.0F);
		}
	}
}
