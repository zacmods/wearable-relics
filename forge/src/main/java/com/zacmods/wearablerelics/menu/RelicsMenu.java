package com.zacmods.wearablerelics.menu;

import com.zacmods.wearablerelics.RelicSlots;
import com.zacmods.wearablerelics.WearableRelics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The Relics panel: the Necklace and Pendant slots above the player's inventory.
 * On the server it edits the player's {@link RelicSlots}; on the client the game fills in a copy.
 */
public class RelicsMenu extends AbstractContainerMenu {
	public static final int NECKLACE_X = 62;
	public static final int PENDANT_X = 98;
	public static final int RELIC_Y = 20;

	private final Container relics;

	/** Client side. */
	public RelicsMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(RelicSlots.SIZE));
	}

	/** Server side. */
	public RelicsMenu(int containerId, Inventory inventory, Container relics) {
		super(ModMenus.RELICS.get(), containerId);
		checkContainerSize(relics, RelicSlots.SIZE);
		this.relics = relics;

		this.addSlot(new RelicSlot(relics, RelicSlots.NECKLACE, NECKLACE_X, RELIC_Y, WearableRelics.id("container/slots/necklace")));
		this.addSlot(new RelicSlot(relics, RelicSlots.PENDANT, PENDANT_X, RELIC_Y, WearableRelics.id("container/slots/pendant")));
		this.addStandardInventorySlots(inventory, 8, 51);
	}

	@Override
	public boolean stillValid(Player player) {
		return player.isAlive();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack moved = ItemStack.EMPTY;
		Slot slot = this.slots.get(slotIndex);
		if (slot.hasItem()) {
			ItemStack stack = slot.getItem();
			moved = stack.copy();
			if (slotIndex < RelicSlots.SIZE) {
				if (!this.moveItemStackTo(stack, RelicSlots.SIZE, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, RelicSlots.SIZE, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return moved;
	}

	private static final class RelicSlot extends Slot {
		private final Identifier emptyIcon;

		RelicSlot(Container container, int index, int x, int y, Identifier emptyIcon) {
			super(container, index, x, y, Slot.Section.EQUIPMENT);
			this.emptyIcon = emptyIcon;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return RelicSlots.canWear(this.getContainerSlot(), stack);
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public @Nullable Identifier getNoItemIcon() {
			return this.emptyIcon;
		}
	}
}
