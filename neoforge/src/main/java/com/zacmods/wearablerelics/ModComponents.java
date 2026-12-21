package com.zacmods.wearablerelics;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item data stored on a Beacon Amulet.
 * <ul>
 *     <li>{@code wearablerelics:beacon_effect} - id of the mob effect it grants, e.g. {@code minecraft:speed}</li>
 *     <li>{@code wearablerelics:beacon_level} - 1 or 2</li>
 * </ul>
 * Both are plain values so recipes (data packs) can set them directly. Same ids and formats as the Fabric build.
 */
public final class ModComponents {
	public static final DeferredRegister.DataComponents COMPONENTS =
			DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WearableRelics.MOD_ID);

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Identifier>> BEACON_EFFECT =
			COMPONENTS.registerComponentType("beacon_effect", builder -> builder
					.persistent(Identifier.CODEC)
					.networkSynchronized(Identifier.STREAM_CODEC));

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BEACON_LEVEL =
			COMPONENTS.registerComponentType("beacon_level", builder -> builder
					.persistent(Codec.intRange(1, 2))
					.networkSynchronized(ByteBufCodecs.VAR_INT));

	private ModComponents() {
	}
}
