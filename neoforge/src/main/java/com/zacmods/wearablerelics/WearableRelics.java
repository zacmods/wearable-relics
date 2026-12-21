package com.zacmods.wearablerelics;

import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wearable Relics (NeoForge): turns a Totem of Undying or a Beacon into an amulet worn in a Trinkets slot.
 */
@Mod(WearableRelics.MOD_ID)
public class WearableRelics {
	public static final String MOD_ID = "wearablerelics";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public WearableRelics(IEventBus modBus) {
		ModComponents.COMPONENTS.register(modBus);
		ModItems.ITEMS.register(modBus);
		modBus.addListener(WearableRelics::addToCreativeTabs);
		TotemAmuletHandler.register();

		LOGGER.info("Wearable Relics loaded");
	}

	private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) {
			return;
		}

		event.accept(ModItems.EMPTY_AMULET.get());
		event.accept(ModItems.TOTEM_AMULET.get());
		for (Identifier effect : BeaconAmuletItem.CREATIVE_EFFECTS) {
			event.accept(BeaconAmuletItem.create(effect, 1));
		}
		for (Identifier effect : BeaconAmuletItem.CREATIVE_EFFECTS) {
			event.accept(BeaconAmuletItem.create(effect, 2));
		}
	}
}
