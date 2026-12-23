package com.zacmods.wearablerelics.item;

import com.zacmods.wearablerelics.RelicSlots;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * Worn in the Necklace slot. When the wearer would die, it acts like a Totem of Undying
 * and then turns back into an Empty Amulet. The actual save happens in
 * {@link com.zacmods.wearablerelics.TotemAmuletHandler}.
 */
public class TotemAmuletItem extends Item {
	public TotemAmuletItem(Properties properties) {
		super(properties);
	}

	/** Right-clicking the amulet puts it on (swapping with a worn one). */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return WearableAmulet.wear(level, player, hand, RelicSlots.NECKLACE);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
								Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.wearablerelics.totem_amulet").withStyle(ChatFormatting.GOLD));
		tooltip.accept(Component.translatable("tooltip.wearablerelics.totem_amulet.slot").withStyle(ChatFormatting.GRAY));
		tooltip.accept(WearableAmulet.howToWear());
	}
}
