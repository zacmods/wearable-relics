package com.zacmods.wearablerelics;

import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import com.zacmods.wearablerelics.item.EmptyAmuletItem;
import com.zacmods.wearablerelics.item.TotemAmuletItem;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WearableRelics.MOD_ID);

	public static final DeferredItem<EmptyAmuletItem> EMPTY_AMULET = ITEMS.registerItem("empty_amulet",
			EmptyAmuletItem::new, properties -> properties.stacksTo(16));

	public static final DeferredItem<TotemAmuletItem> TOTEM_AMULET = ITEMS.registerItem("totem_amulet",
			TotemAmuletItem::new, properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));

	// NeoForge registers data components before items, so the default level can be set here.
	public static final DeferredItem<BeaconAmuletItem> BEACON_AMULET = ITEMS.registerItem("beacon_amulet",
			BeaconAmuletItem::new, properties -> properties.stacksTo(1).rarity(Rarity.RARE)
					.component(ModComponents.BEACON_LEVEL.get(), 1));

	private ModItems() {
	}
}
