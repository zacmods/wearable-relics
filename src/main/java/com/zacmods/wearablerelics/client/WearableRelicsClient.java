package com.zacmods.wearablerelics.client;

import com.zacmods.wearablerelics.ModItems;
import com.zacmods.wearablerelics.WearableRelics;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.client.renderer.element.TrinketRenderElements;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/**
 * Client side: shows a small Totem Amulet icon just left of the health hearts while one is worn,
 * and lets the worn Beacon necklace sit on top of a chestplate.
 */
public class WearableRelicsClient implements ClientModInitializer {
	private static final Identifier ICON = WearableRelics.id("hud/totem_amulet");
	/** Same size as a heart. */
	private static final int SIZE = 9;
	/** Hearts start 91 px left of the screen's centre; the icon sits one heart-width plus a gap before them. */
	private static final int HEARTS_LEFT_OFFSET = 91;
	private static final int GAP = 2;

	@Override
	public void onInitializeClient() {
		// Lets the files in assets/wearablerelics/trinkets/ draw the necklaces on top of a chestplate.
		TrinketRenderElements.ID_MAPPER.put(WearableRelics.id("chestplate_aware"), ChestplateAwareElement.CODEC);

		HudElementRegistry.attachElementAfter(VanillaHudElements.HEALTH_BAR,
				WearableRelics.id("totem_amulet_indicator"), WearableRelicsClient::extractIcon);
	}

	private static void extractIcon(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		// Only where hearts are shown (not Creative or Spectator). Hiding the HUD (F1) hides this too.
		if (player == null || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
			return;
		}

		if (TrinketsApi.getAttachment(player).findFirst(ModItems.TOTEM_AMULET, true).isEmpty()) {
			return;
		}

		int x = graphics.guiWidth() / 2 - HEARTS_LEFT_OFFSET - SIZE - GAP - bracketCounterWidth(player);
		int y = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(VanillaHudElements.HEALTH_BAR);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ICON, x, y, SIZE, SIZE);
	}

	/** Armor Brackets' 1-Up Pants draw their own totem and "x3" in the same spot; this mod's icon then goes to their left. */
	private static final Identifier BRACKET_TOTEMS = Identifier.fromNamespaceAndPath("armorbrackets", "totems");

	/** Width of Armor Brackets' life counter (icon, gap, "x3", gap) while it is showing, otherwise 0. */
	@SuppressWarnings("unchecked")
	private static int bracketCounterWidth(Player player) {
		net.minecraft.core.component.DataComponentType<?> type =
				net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(BRACKET_TOTEMS);
		if (type == null) {
			return 0;
		}
		Object lives = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS)
				.get((net.minecraft.core.component.DataComponentType<Object>) type);
		if (!(lives instanceof Integer count) || count <= 0) {
			return 0;
		}
		return SIZE + 1 + Minecraft.getInstance().font.width("x" + count) + GAP;
	}
}
