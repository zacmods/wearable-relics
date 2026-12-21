package com.zacmods.wearablerelics;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Makes a worn Totem Amulet save its wearer from death, exactly like a Totem of Undying,
 * then turns it back into an Empty Amulet.
 *
 * <p>NeoForge fires {@link LivingDeathEvent} only after vanilla has already tried a Totem of Undying
 * held in either hand, so a real totem in hand is always used before the amulet.
 */
public final class TotemAmuletHandler {
	/** Entity event that plays the totem sound, particles and on-screen animation. */
	private static final byte TOTEM_EVENT = 35;

	private TotemAmuletHandler() {
	}

	public static void register() {
		// High priority so the wearer is saved before other mods react to the death (drops, messages...).
		NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, TotemAmuletHandler::onLivingDeath);
	}

	private static void onLivingDeath(LivingDeathEvent event) {
		LivingEntity entity = event.getEntity();
		if (entity.level().isClientSide()) {
			return;
		}

		// Totems never work against /kill or falling out of the world; neither does the amulet.
		if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return;
		}

		Optional<TrinketSlotAccess> worn = TrinketsApi.getAttachment(entity).findFirst(ModItems.TOTEM_AMULET.get(), true);
		if (worn.isEmpty()) {
			return;
		}

		// Spend the totem: the amulet stays in the slot as an Empty Amulet, ready to be refilled.
		worn.get().set(new ItemStack(ModItems.EMPTY_AMULET.get()));
		revive(entity);
		event.setCanceled(true);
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
