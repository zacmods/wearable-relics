package com.zacmods.wearablerelics;

import com.zacmods.wearablerelics.client.WearableRelicsClient;
import com.zacmods.wearablerelics.ingredient.ModIngredients;
import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import com.zacmods.wearablerelics.menu.ModMenus;
import com.zacmods.wearablerelics.network.RelicNetwork;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wearable Relics (Forge): turns a Totem of Undying or a Beacon into an amulet worn in a Necklace or
 * Pendant slot. Forge has no Trinkets, so this build adds those two slots itself (see {@link RelicSlots}).
 */
@Mod(WearableRelics.MOD_ID)
public final class WearableRelics {
	public static final String MOD_ID = "wearablerelics";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public WearableRelics(FMLJavaModLoadingContext context) {
		BusGroup modBus = context.getModBusGroup();

		ModComponents.COMPONENTS.register(modBus);
		ModItems.ITEMS.register(modBus);
		ModMenus.MENUS.register(modBus);
		ModIngredients.SERIALIZERS.register(modBus);

		FMLCommonSetupEvent.getBus(modBus).addListener(event -> RelicNetwork.init());
		BuildCreativeModeTabContentsEvent.BUS.addListener(WearableRelics::addToCreativeTabs);

		RelicSlots.registerEvents();
		TotemAmuletHandler.register();

		if (FMLEnvironment.dist == Dist.CLIENT) {
			WearableRelicsClient.init(modBus);
		}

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
