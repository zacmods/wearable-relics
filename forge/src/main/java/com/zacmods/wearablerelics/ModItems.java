package com.zacmods.wearablerelics;

import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import com.zacmods.wearablerelics.item.EmptyAmuletItem;
import com.zacmods.wearablerelics.item.TotemAmuletItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WearableRelics.MOD_ID);

	public static final RegistryObject<Item> EMPTY_AMULET = ITEMS.register("empty_amulet",
			() -> new EmptyAmuletItem(new Item.Properties().setId(ITEMS.key("empty_amulet")).stacksTo(16)));

	public static final RegistryObject<Item> TOTEM_AMULET = ITEMS.register("totem_amulet",
			() -> new TotemAmuletItem(new Item.Properties().setId(ITEMS.key("totem_amulet"))
					.stacksTo(1).rarity(Rarity.UNCOMMON)));

	// No default beacon_level here: a missing level counts as level I everywhere it's read.
	public static final RegistryObject<Item> BEACON_AMULET = ITEMS.register("beacon_amulet",
			() -> new BeaconAmuletItem(new Item.Properties().setId(ITEMS.key("beacon_amulet"))
					.stacksTo(1).rarity(Rarity.RARE)));

	private ModItems() {
	}
}
