package com.zacmods.wearablerelics;

import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import com.zacmods.wearablerelics.network.RelicNetwork;
import com.zacmods.wearablerelics.network.RelicSyncPacket;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Necklace and Pendant slots every player has on Forge, where Trinkets isn't available.
 *
 * <p>Saved with the player, kept through dimension changes and (with keepInventory) death, dropped on
 * death otherwise, and sent to the player and everyone who can see them, so the HUD icon and the worn
 * Beacon necklace show up on clients.
 */
@AutoRegisterCapability
public final class RelicSlots extends SimpleContainer {
	public static final int NECKLACE = 0;
	public static final int PENDANT = 1;
	public static final int SIZE = 2;

	public static final Capability<RelicSlots> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {
	});

	private static final String[] SAVE_KEYS = {"necklace", "pendant"};

	/** Set whenever a slot changes on the server; the next player tick sends the new contents out. */
	private boolean needsSync = true;
	/** The pendant whose effect was last applied, so taking it off (or swapping it) removes that effect. */
	private ItemStack appliedPendant = ItemStack.EMPTY;

	public RelicSlots() {
		super(SIZE);
	}

	/** What each slot accepts: the Totem Amulet (or the Empty Amulet it leaves behind) as a necklace, the Beacon Amulet as a pendant. */
	public static boolean canWear(int slot, ItemStack stack) {
		return switch (slot) {
			case NECKLACE -> stack.is(ModItems.TOTEM_AMULET.get()) || stack.is(ModItems.EMPTY_AMULET.get());
			case PENDANT -> stack.is(ModItems.BEACON_AMULET.get());
			default -> false;
		};
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return canWear(slot, stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public void setChanged() {
		super.setChanged();
		this.needsSync = true;
	}

	public static @Nullable RelicSlots get(@Nullable Player player) {
		if (player == null) {
			return null;
		}
		return player.getCapability(CAPABILITY).orElse(null);
	}

	public static ItemStack getWorn(@Nullable Player player, int slot) {
		RelicSlots slots = get(player);
		return slots == null ? ItemStack.EMPTY : slots.getItem(slot);
	}

	/** Replaces the contents with what the server sent, without marking anything to send back out. */
	public void setFromServer(ItemStack necklace, ItemStack pendant) {
		this.getItems().set(NECKLACE, necklace);
		this.getItems().set(PENDANT, pendant);
	}

	private void copyFrom(RelicSlots other) {
		for (int i = 0; i < SIZE; i++) {
			this.getItems().set(i, other.getItem(i).copy());
		}
		this.needsSync = true;
	}

	// ---- Saving ----

	private CompoundTag save(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		var ops = registries.createSerializationContext(NbtOps.INSTANCE);
		for (int i = 0; i < SIZE; i++) {
			ItemStack stack = this.getItem(i);
			if (!stack.isEmpty()) {
				int slot = i;
				ItemStack.CODEC.encodeStart(ops, stack).ifSuccess(encoded -> tag.put(SAVE_KEYS[slot], encoded));
			}
		}
		return tag;
	}

	private void load(HolderLookup.Provider registries, CompoundTag tag) {
		var ops = registries.createSerializationContext(NbtOps.INSTANCE);
		for (int i = 0; i < SIZE; i++) {
			Tag saved = tag.get(SAVE_KEYS[i]);
			ItemStack stack = saved == null ? ItemStack.EMPTY
					: ItemStack.CODEC.parse(ops, saved)
							.resultOrPartial(error -> WearableRelics.LOGGER.warn("Couldn't load a worn relic: {}", error))
							.orElse(ItemStack.EMPTY);
			this.getItems().set(i, stack);
		}
		this.needsSync = true;
	}

	private static final class Provider implements ICapabilitySerializable<CompoundTag> {
		private final RelicSlots slots = new RelicSlots();
		private final LazyOptional<RelicSlots> optional = LazyOptional.of(() -> this.slots);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
			return capability == CAPABILITY ? this.optional.cast() : LazyOptional.empty();
		}

		@Override
		public CompoundTag serializeNBT(HolderLookup.Provider registries) {
			return this.slots.save(registries);
		}

		@Override
		public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
			this.slots.load(registries, tag);
		}
	}

	// ---- Events ----

	public static void registerEvents() {
		AttachCapabilitiesEvent.Entities.BUS.addListener(RelicSlots::attach);
		PlayerEvent.Clone.BUS.addListener(RelicSlots::onClone);
		LivingDropsEvent.BUS.addListener(RelicSlots::onDrops);
		TickEvent.PlayerTickEvent.Post.BUS.addListener(RelicSlots::onPlayerTick);
		PlayerEvent.StartTracking.BUS.addListener(RelicSlots::onStartTracking);
		PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> markForSync(event.getEntity()));
		PlayerEvent.PlayerRespawnEvent.BUS.addListener(event -> markForSync(event.getEntity()));
		PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(event -> markForSync(event.getEntity()));
	}

	private static void attach(AttachCapabilitiesEvent.Entities event) {
		if (event.getObject() instanceof Player) {
			event.addCapability(WearableRelics.id("relics"), new Provider());
		}
	}

	private static void markForSync(Player player) {
		RelicSlots slots = get(player);
		if (slots != null) {
			slots.needsSync = true;
		}
	}

	/** A new player object is made on respawn and on leaving the End; carry the worn relics over. */
	private static void onClone(PlayerEvent.Clone event) {
		Player original = event.getOriginal();
		original.reviveCaps();
		try {
			RelicSlots from = get(original);
			RelicSlots to = get(event.getEntity());
			if (from != null && to != null) {
				// On death without keepInventory the slots were already emptied into the drops.
				to.copyFrom(from);
			}
		} finally {
			original.invalidateCaps();
		}
	}

	/** Without keepInventory, worn relics drop on death like the rest of the inventory. */
	private static void onDrops(LivingDropsEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) {
			return;
		}
		if (level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}

		RelicSlots slots = get(player);
		if (slots == null) {
			return;
		}
		for (int i = 0; i < SIZE; i++) {
			ItemStack stack = slots.removeItemNoUpdate(i);
			if (!stack.isEmpty()) {
				ItemEntity drop = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3, player.getZ(), stack);
				drop.setDefaultPickUpDelay();
				event.getDrops().add(drop);
			}
		}
		slots.setChanged();
	}

	private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
		if (!(event.player() instanceof ServerPlayer player)) {
			return;
		}
		RelicSlots slots = get(player);
		if (slots == null) {
			return;
		}

		// Beacon Amulet: swap effects when the pendant changes, then keep the effect topped up.
		ItemStack pendant = slots.getItem(PENDANT);
		if (!ItemStack.matches(pendant, slots.appliedPendant)) {
			BeaconAmuletItem.removeEffect(slots.appliedPendant, player);
			slots.appliedPendant = pendant.copy();
			BeaconAmuletItem.applyEffect(pendant, player);
		} else if (player.tickCount % 20 == 0) {
			BeaconAmuletItem.applyEffect(pendant, player);
		}

		if (slots.needsSync) {
			slots.needsSync = false;
			RelicNetwork.sendToTrackingAndSelf(player, slots.syncPacket(player));
		}
	}

	private static void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof Player target && event.getEntity() instanceof ServerPlayer watcher) {
			RelicSlots slots = get(target);
			if (slots != null) {
				RelicNetwork.sendTo(watcher, slots.syncPacket(target));
			}
		}
	}

	private RelicSyncPacket syncPacket(Player owner) {
		return new RelicSyncPacket(owner.getId(), this.getItem(NECKLACE).copy(), this.getItem(PENDANT).copy());
	}
}
