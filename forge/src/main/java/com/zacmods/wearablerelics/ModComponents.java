package com.zacmods.wearablerelics;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Item data stored on a Beacon Amulet.
 * <ul>
 *     <li>{@code wearablerelics:beacon_effect} - id of the mob effect it grants, e.g. {@code minecraft:speed}</li>
 *     <li>{@code wearablerelics:beacon_level} - 1 or 2 (missing counts as 1)</li>
 * </ul>
 * Both are plain values so recipes (data packs) can set them directly. Same ids and formats as the Fabric build.
 */
public final class ModComponents {
	public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
			DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, WearableRelics.MOD_ID);

	public static final RegistryObject<DataComponentType<Identifier>> BEACON_EFFECT = COMPONENTS.register("beacon_effect",
			() -> DataComponentType.<Identifier>builder()
					.persistent(Identifier.CODEC)
					.networkSynchronized(Identifier.STREAM_CODEC)
					.build());

	public static final RegistryObject<DataComponentType<Integer>> BEACON_LEVEL = COMPONENTS.register("beacon_level",
			() -> DataComponentType.<Integer>builder()
					.persistent(Codec.intRange(1, 2))
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build());

	private ModComponents() {
	}
}
