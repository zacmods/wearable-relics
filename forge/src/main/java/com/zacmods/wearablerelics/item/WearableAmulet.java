package com.zacmods.wearablerelics.item;

import com.zacmods.wearablerelics.RelicSlots;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Shared by the Totem and Beacon Amulets: right-click to put the amulet on, like a piece of armor. */
final class WearableAmulet {
	private WearableAmulet() {
	}

	/**
	 * Puts the held amulet into its slot. Whatever was already there goes back to the hand, the way
	 * right-clicking a chestplate swaps it with the one you're wearing.
	 */
	static InteractionResult wear(Level level, Player player, InteractionHand hand, int slot) {
		ItemStack held = player.getItemInHand(hand);
		RelicSlots slots = RelicSlots.get(player);
		if (slots == null || held.getCount() != 1) {
			return InteractionResult.PASS;
		}

		ItemStack worn = slots.getItem(slot);
		if (!level.isClientSide()) {
			slots.setItem(slot, held.copy());
			player.setItemInHand(hand, worn.copy());
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.ARMOR_EQUIP_CHAIN, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	static Component howToWear() {
		return Component.translatable("tooltip.wearablerelics.how_to_wear",
				Component.keybind("key.wearablerelics.open_relics")).withStyle(ChatFormatting.DARK_GRAY);
	}
}
