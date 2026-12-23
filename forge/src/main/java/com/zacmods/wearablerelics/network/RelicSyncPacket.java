package com.zacmods.wearablerelics.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** Server to client: what a player is wearing in their Necklace and Pendant slots. */
public record RelicSyncPacket(int entityId, ItemStack necklace, ItemStack pendant) {
	public static final StreamCodec<RegistryFriendlyByteBuf, RelicSyncPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, RelicSyncPacket::entityId,
			ItemStack.OPTIONAL_STREAM_CODEC, RelicSyncPacket::necklace,
			ItemStack.OPTIONAL_STREAM_CODEC, RelicSyncPacket::pendant,
			RelicSyncPacket::new);
}
