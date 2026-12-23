package com.zacmods.wearablerelics.client;

import com.zacmods.wearablerelics.RelicSlots;
import com.zacmods.wearablerelics.network.RelicSyncPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Client-only half of the network code; only loaded when a packet arrives on the client. */
public final class ClientPacketHandler {
	private ClientPacketHandler() {
	}

	public static void handleSync(RelicSyncPacket packet) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || !(minecraft.level.getEntity(packet.entityId()) instanceof Player player)) {
			return;
		}
		RelicSlots slots = RelicSlots.get(player);
		if (slots != null) {
			slots.setFromServer(packet.necklace(), packet.pendant());
		}
	}
}
