package com.zacmods.wearablerelics;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.listener.Priority;

/**
 * Makes a worn Totem Amulet save its wearer from death, exactly like a Totem of Undying,
 * then turns it back into an Empty Amulet.
 *
 * <p>Forge fires {@link LivingDeathEvent} only after vanilla has already tried a Totem of Undying
 * held in either hand, so a real totem in hand is always used before the amulet.
 */
public final class TotemAmuletHandler {
	/** Entity event that plays the totem sound, particles and on-screen animation. */
	private static final byte TOTEM_EVENT = 35;

	private TotemAmuletHandler() {
	}

	public static void register() {
		// High priority so the wearer is saved before other mods react to the death (drops, messages...).
		// Returning true cancels the death.
		LivingDeathEvent.BUS.addListener(Priority.HIGH, event -> {
			return trySave(event);
		});
	}

	private static boolean trySave(LivingDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide() || !(entity instanceof Player player)) {
			return false;
		}

		// Totems never work against /kill or falling out of the world; neither does the amulet.
		if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}

		RelicSlots slots = RelicSlots.get(player);
		if (slots == null || !slots.getItem(RelicSlots.NECKLACE).is(ModItems.TOTEM_AMULET.get())) {
			return false;
		}

		// Spend the totem: the amulet stays in the slot as an Empty Amulet, ready to be refilled.
		slots.setItem(RelicSlots.NECKLACE, new ItemStack(ModItems.EMPTY_AMULET.get()));
		revive(player);
		return true;
	}

	/** Same result as vanilla's Totem of Undying. */
	private static void revive(LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			player.awardStat(Stats.ITEM_USED.get(ModItems.TOTEM_AMULET.get()));
		}

		entity.setHealth(1.0F);
		entity.removeAllEffects();
		entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
		entity.level().broadcastEntityEvent(entity, TOTEM_EVENT);
	}
}
