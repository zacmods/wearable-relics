package com.zacmods.wearablerelics.ingredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.zacmods.wearablerelics.item.BeaconAmuletItem;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import org.jspecify.annotations.Nullable;

/**
 * Matches a Beacon Amulet of one level, so the Nether Star upgrade only takes level I amulets.
 * The Fabric and NeoForge builds use their loader's component ingredient for this; Forge has none,
 * so in JSON: {@code {"type": "wearablerelics:beacon_level", "items": "wearablerelics:beacon_amulet", "level": 1}}.
 */
public class BeaconLevelIngredient extends AbstractIngredient {
	private final int level;

	public BeaconLevelIngredient(HolderSet<Item> items, int level) {
		super(items);
		this.level = level;
	}

	@Override
	public boolean test(@Nullable ItemStack input) {
		return input != null && input.is(this.values) && BeaconAmuletItem.getLevel(input) == this.level;
	}

	@Override
	public boolean isSimple() {
		return false;
	}

	@Override
	public IIngredientSerializer<? extends Ingredient> serializer() {
		return SERIALIZER;
	}

	public static final MapCodec<BeaconLevelIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Ingredient.NON_AIR_HOLDER_SET_CODEC.fieldOf("items").forGetter(i -> i.values),
			Codec.intRange(1, 2).fieldOf("level").forGetter(i -> i.level)
	).apply(instance, BeaconLevelIngredient::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, BeaconLevelIngredient> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.holderSet(Registries.ITEM), i -> i.values,
			ByteBufCodecs.VAR_INT, i -> i.level,
			BeaconLevelIngredient::new);

	public static final IIngredientSerializer<BeaconLevelIngredient> SERIALIZER = new IIngredientSerializer<>() {
		@Override
		public MapCodec<? extends BeaconLevelIngredient> codec() {
			return CODEC;
		}

		@Override
		public void write(RegistryFriendlyByteBuf buffer, BeaconLevelIngredient value) {
			STREAM_CODEC.encode(buffer, value);
		}

		@Override
		public BeaconLevelIngredient read(RegistryFriendlyByteBuf buffer) {
			return STREAM_CODEC.decode(buffer);
		}
	};
}
