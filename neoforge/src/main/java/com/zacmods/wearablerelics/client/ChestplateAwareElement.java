package com.zacmods.wearablerelics.client;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import eu.pb4.trinkets.api.client.renderer.element.TrinketRenderElement;
import eu.pb4.trinkets.api.client.renderer.element.TrinketRenderElements;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/**
 * A Trinkets render element that picks between two looks: {@code default}, and
 * {@code over_chestplate} when the wearer has a chestplate on.
 *
 * <p>A chestplate is drawn one pixel out from the chest, so a necklace drawn snug on the chest
 * ends up inside it. The {@code over_chestplate} look moves the necklace out onto the armor.
 */
public record ChestplateAwareElement(TrinketRenderElement normal, TrinketRenderElement overChestplate)
		implements TrinketRenderElement {

	public static final MapCodec<ChestplateAwareElement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			TrinketRenderElements.CODEC.fieldOf("default").forGetter(ChestplateAwareElement::normal),
			TrinketRenderElements.CODEC.fieldOf("over_chestplate").forGetter(ChestplateAwareElement::overChestplate)
	).apply(instance, ChestplateAwareElement::new));

	@Override
	public MapCodec<? extends TrinketRenderElement> type() {
		return CODEC;
	}

	@Override
	public Baked bake(BakingContext context) {
		Baked normal = this.normal.bake(context);
		Baked overChestplate = this.overChestplate.bake(context);

		return (owner, item, access, level, renderContext, state) ->
				(wearsChestplate(owner) ? overChestplate : normal)
						.apply(owner, item, access, level, renderContext, state);
	}

	@Override
	public void resolveDependencies(Resolver resolver) {
		this.normal.resolveDependencies(resolver);
		this.overChestplate.resolveDependencies(resolver);
	}

	/** True when the chest slot holds armor that is drawn on the body (an Elytra is drawn on the back, so it doesn't count). */
	private static boolean wearsChestplate(LivingEntity owner) {
		ItemStack chest = owner.getItemBySlot(EquipmentSlot.CHEST);
		if (chest.isEmpty() || chest.has(DataComponents.GLIDER)) {
			return false;
		}

		Equippable equippable = chest.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == EquipmentSlot.CHEST && equippable.assetId().isPresent();
	}
}
