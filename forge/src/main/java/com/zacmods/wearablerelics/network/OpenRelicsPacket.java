package com.zacmods.wearablerelics.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Client to server: open the Relics panel (sent by the key binding and the button in the inventory). */
public record OpenRelicsPacket() {
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenRelicsPacket> STREAM_CODEC =
			StreamCodec.unit(new OpenRelicsPacket());
}
