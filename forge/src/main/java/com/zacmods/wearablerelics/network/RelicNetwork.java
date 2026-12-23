package com.zacmods.wearablerelics.network;

import com.zacmods.wearablerelics.RelicSlots;
import com.zacmods.wearablerelics.WearableRelics;
import com.zacmods.wearablerelics.client.ClientPacketHandler;
import com.zacmods.wearablerelics.menu.RelicsMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.Channel.VersionTest;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class RelicNetwork {
	private static final int PROTOCOL_VERSION = 1;

	private static final SimpleChannel CHANNEL = ChannelBuilder
			.named(WearableRelics.id("main"))
			.clientAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
			.serverAcceptedVersions(VersionTest.exact(PROTOCOL_VERSION))
			.networkProtocolVersion(PROTOCOL_VERSION)
			.simpleChannel()
			.play()
				.clientbound()
					.addMain(RelicSyncPacket.class, RelicSyncPacket.STREAM_CODEC, RelicNetwork::handleSync)
				.serverbound()
					.addMain(OpenRelicsPacket.class, OpenRelicsPacket.STREAM_CODEC, RelicNetwork::handleOpen)
			.build();

	private RelicNetwork() {
	}

	/** Loads this class, which builds and registers the channel. */
	public static void init() {
	}

	public static void sendToTrackingAndSelf(ServerPlayer player, RelicSyncPacket packet) {
		CHANNEL.send(packet, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(player));
	}

	public static void sendTo(ServerPlayer player, RelicSyncPacket packet) {
		CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
	}

	public static void openRelicsFromClient() {
		CHANNEL.send(new OpenRelicsPacket(), PacketDistributor.SERVER.noArg());
	}

	private static void handleSync(RelicSyncPacket packet, CustomPayloadEvent.Context context) {
		context.enqueueWork(() -> ClientPacketHandler.handleSync(packet));
		context.setPacketHandled(true);
	}

	private static void handleOpen(OpenRelicsPacket packet, CustomPayloadEvent.Context context) {
		ServerPlayer player = context.getSender();
		context.enqueueWork(() -> {
			if (player == null || player.isSpectator()) {
				return;
			}
			RelicSlots slots = RelicSlots.get(player);
			if (slots == null) {
				return;
			}
			player.openMenu(new SimpleMenuProvider(
					(containerId, inventory, p) -> new RelicsMenu(containerId, inventory, slots),
					Component.translatable("container.wearablerelics.relics")), buffer -> {
			});
		});
		context.setPacketHandled(true);
	}
}
