package com.zacmods.wearablerelics.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.zacmods.wearablerelics.ModItems;
import com.zacmods.wearablerelics.RelicSlots;
import com.zacmods.wearablerelics.WearableRelics;
import com.zacmods.wearablerelics.menu.ModMenus;
import com.zacmods.wearablerelics.menu.RelicsMenu;
import com.zacmods.wearablerelics.network.RelicNetwork;
import java.lang.ref.WeakReference;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Client side: the Relics panel (key binding and inventory button), a small Totem Amulet icon just left
 * of the health hearts while one is worn, and the worn Beacon necklace on the player model.
 */
public final class WearableRelicsClient {
	private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> SCREENS =
			DeferredRegister.create(ClientRegistries.MENU_SCREEN, WearableRelics.MOD_ID);

	// Registered under the menu type's id, which is how the game finds the screen for a menu.
	private static final RegistryObject<MenuScreens.ScreenConstructor<RelicsMenu, RelicsScreen>> RELICS_SCREEN =
			SCREENS.register(ModMenus.RELICS.getId().getPath(), () -> RelicsScreen::new);

	public static final KeyMapping OPEN_RELICS = new KeyMapping("key.wearablerelics.open_relics",
			InputConstants.Type.KEYBOARD, InputConstants.KEY_G, KeyMapping.Category.INVENTORY);

	private static final Identifier HUD_ICON = WearableRelics.id("hud/totem_amulet");
	/** Same size as a heart. */
	private static final int SIZE = 9;
	/** Hearts start 91 px left of the screen's centre; the icon sits one heart-width plus a gap before them. */
	private static final int HEARTS_LEFT_OFFSET = 91;
	/** The first row of hearts is this far above the bottom of the screen. */
	private static final int HEARTS_FROM_BOTTOM = 39;
	private static final int GAP = 2;

	private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
			WearableRelics.id("relics_button"), WearableRelics.id("relics_button_highlighted"));
	/** Next to the recipe book button, below the crafting grid. */
	private static final int BUTTON_X = 126;
	private static final int BUTTON_Y = 61;

	private static WeakReference<ImageButton> inventoryButton = new WeakReference<>(null);

	private WearableRelicsClient() {
	}

	public static void init(BusGroup modBus) {
		SCREENS.register(modBus);

		RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(OPEN_RELICS));
		TickEvent.ClientTickEvent.Post.BUS.addListener(event -> onClientTick());

		AddGuiOverlayLayersEvent.BUS.addListener(event -> event.getLayeredDraw().addAbove(
				ForgeLayeredDraw.HOTBAR_AND_DECOS, WearableRelics.id("totem_amulet_indicator"),
				ForgeLayeredDraw.HEALTH_BAR, WearableRelicsClient::extractIcon));

		EntityRenderersEvent.AddLayers.BUS.addListener(WearableRelicsClient::addLayers);

		ScreenEvent.Init.Post.BUS.addListener(WearableRelicsClient::addInventoryButton);
		ScreenEvent.Render.Pre.BUS.addListener(WearableRelicsClient::placeInventoryButton);
	}

	private static void onClientTick() {
		Minecraft minecraft = Minecraft.getInstance();
		while (OPEN_RELICS.consumeClick()) {
			if (minecraft.player != null && minecraft.gui.screen() == null) {
				RelicNetwork.openRelicsFromClient();
			}
		}
	}

	private static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (var modelType : event.getModelTypes()) {
			AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(modelType);
			if (renderer != null) {
				renderer.addLayer(new RelicNecklaceLayer(renderer));
			}
		}
	}

	/** A button in the survival inventory that opens the Relics panel. */
	private static void addInventoryButton(ScreenEvent.Init.Post event) {
		if (!(event.getScreen() instanceof InventoryScreen screen)) {
			return;
		}
		ImageButton button = new ImageButton(screen.getGuiLeft() + BUTTON_X, screen.getGuiTop() + BUTTON_Y, 20, 18,
				BUTTON_SPRITES, pressed -> RelicNetwork.openRelicsFromClient());
		button.setTooltip(Tooltip.create(Component.translatable("gui.wearablerelics.relics_button")));
		event.addListener(button);
		inventoryButton = new WeakReference<>(button);
	}

	/** Opening the recipe book slides the inventory sideways; keep the button with it. */
	private static void placeInventoryButton(ScreenEvent.Render.Pre event) {
		ImageButton button = inventoryButton.get();
		if (button != null && event.getScreen() instanceof InventoryScreen screen) {
			button.setX(screen.getGuiLeft() + BUTTON_X);
			button.setY(screen.getGuiTop() + BUTTON_Y);
		}
	}

	private static void extractIcon(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		// Only where hearts are shown (not Creative or Spectator). Hiding the HUD (F1) hides this too.
		if (player == null || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer()) {
			return;
		}
		if (!RelicSlots.getWorn(player, RelicSlots.NECKLACE).is(ModItems.TOTEM_AMULET.get())) {
			return;
		}

		int x = graphics.guiWidth() / 2 - HEARTS_LEFT_OFFSET - SIZE - GAP - bracketCounterWidth(player);
		int y = graphics.guiHeight() - HEARTS_FROM_BOTTOM;
		graphics.blitSprite(GuiPipeline.TEXTURED, HUD_ICON, x, y, SIZE, SIZE);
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
