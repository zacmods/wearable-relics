package com.zacmods.wearablerelics.client;

import com.zacmods.wearablerelics.ModItems;
import com.zacmods.wearablerelics.WearableRelics;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.client.renderer.element.TrinketRenderElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Client side: shows a small Totem Amulet icon just left of the health hearts while one is worn,
 * and lets the worn Beacon necklace sit on top of a chestplate.
 */
@Mod(value = WearableRelics.MOD_ID, dist = Dist.CLIENT)
public class WearableRelicsClient {
	private static final Identifier ICON = WearableRelics.id("hud/totem_amulet");
	/** Same size as a heart. */
	private static final int SIZE = 9;
	/** Hearts start 91 px left of the screen's centre; the icon sits one heart-width plus a gap before them. */
	private static final int HEARTS_LEFT_OFFSET = 91;
	private static final int GAP = 2;

	public WearableRelicsClient(IEventBus modBus) {
		// Lets the files in assets/wearablerelics/trinkets/ draw the necklaces on top of a chestplate.
		TrinketRenderElements.ID_MAPPER.put(WearableRelics.id("chestplate_aware"), ChestplateAwareElement.CODEC);

		modBus.addListener(WearableRelicsClient::registerGuiLayers);
	}

	/**
	 * Wraps the vanilla hearts layer instead of adding a separate one, so the icon is drawn exactly when
	 * the hearts are: not in Creative or Spectator, and not while the HUD is hidden (F1).
	 */
	private static void registerGuiLayers(RegisterGuiLayersEvent event) {
		event.wrapLayer(VanillaGuiLayers.PLAYER_HEALTH,
				hearts -> (graphics, deltaTracker) -> extractWithIcon(hearts, graphics, deltaTracker));
	}

	private static void extractWithIcon(GuiLayer hearts, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		var bars = Minecraft.getInstance().gui.hud;
		// NeoForge stacks the bars on the left of the hotbar; the hearts start at this height
		// and raise it once they are drawn.
		int heartsHeight = bars.leftHeight;
		hearts.render(graphics, deltaTracker);
		if (bars.leftHeight == heartsHeight) {
			return; // Hearts weren't drawn.
		}

		Player player = Minecraft.getInstance().player;
		if (player == null || TrinketsApi.getAttachment(player).findFirst(ModItems.TOTEM_AMULET.get(), true).isEmpty()) {
			return;
		}

		int x = graphics.guiWidth() / 2 - HEARTS_LEFT_OFFSET - SIZE - GAP - bracketCounterWidth(player);
		int y = graphics.guiHeight() - heartsHeight;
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
