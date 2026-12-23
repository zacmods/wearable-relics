package com.zacmods.wearablerelics.ingredient;

import com.zacmods.wearablerelics.WearableRelics;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModIngredients {
	public static final DeferredRegister<IIngredientSerializer<?>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.INGREDIENT_SERIALIZERS, WearableRelics.MOD_ID);

	public static final RegistryObject<IIngredientSerializer<BeaconLevelIngredient>> BEACON_LEVEL =
			SERIALIZERS.register("beacon_level", () -> BeaconLevelIngredient.SERIALIZER);

	private ModIngredients() {
	}
}
