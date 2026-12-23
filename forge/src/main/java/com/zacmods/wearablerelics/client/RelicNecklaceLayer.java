package com.zacmods.wearablerelics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zacmods.wearablerelics.ModItems;
import com.zacmods.wearablerelics.RelicSlots;
import com.zacmods.wearablerelics.WearableRelics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Draws a worn Beacon Amulet on the player's chest, using the same model and placement as the
 * Fabric build's Trinkets render file. The Totem Amulet isn't drawn (it shows beside the hearts instead).
 *
 * <p>A chestplate is drawn one pixel out from the chest, so with one on, the necklace moves out onto the armor.
 */
public class RelicNecklaceLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Item model definition (assets/wearablerelics/items/worn_beacon_necklace.json) for the worn shape. */
	private static final Identifier WORN_MODEL = WearableRelics.id("worn_beacon_necklace");

	// Body cube is 8x12x4 pixels starting at the neck; positions are in blocks from the body's pivot.
	/** Top front of the chest. */
	private static final float NORMAL_Y = 0.0F;
	private static final float NORMAL_Z = -0.125F;
	/** Slightly higher and further out, to sit on a chestplate. */
	private static final float CHESTPLATE_Y = 0.375F - 0.375F * 1.2167F;
	private static final float CHESTPLATE_Z = -0.125F * 1.425F;

	private final ItemStackRenderState itemState = new ItemStackRenderState();

	public RelicNecklaceLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
					   AvatarRenderState state, float yRot, float xRot) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || !(minecraft.level.getEntity(state.id) instanceof Player player)) {
			return;
		}

		ItemStack pendant = RelicSlots.getWorn(player, RelicSlots.PENDANT);
		if (!pendant.is(ModItems.BEACON_AMULET.get())) {
			return;
		}

		ItemStack shown = pendant.copy();
		shown.set(DataComponents.ITEM_MODEL, WORN_MODEL);
		// Level II shimmers in the inventory, but the worn necklace looks the same at both levels.
		shown.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);

		ItemModelResolver resolver = minecraft.getItemModelResolver();
		resolver.updateForLiving(this.itemState, shown, ItemDisplayContext.NONE, player);
		if (this.itemState.isEmpty()) {
			return;
		}

		boolean overChestplate = wearsChestplate(player);
		PlayerModel model = this.getParentModel();

		poseStack.pushPose();
		model.root().translateAndRotate(poseStack);
		model.body.translateAndRotate(poseStack);
		poseStack.translate(0.0F, overChestplate ? CHESTPLATE_Y : NORMAL_Y, overChestplate ? CHESTPLATE_Z : NORMAL_Z);
		poseStack.scale(1.0F, -1.0F, -1.0F);
		this.itemState.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}

	/** True when the chest slot holds armor that is drawn on the body (an Elytra is drawn on the back, so it doesn't count). */
	private static boolean wearsChestplate(Player player) {
		ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
		if (chest.isEmpty() || chest.has(DataComponents.GLIDER)) {
			return false;
		}

		Equippable equippable = chest.get(DataComponents.EQUIPPABLE);
		return equippable != null && equippable.slot() == EquipmentSlot.CHEST && equippable.assetId().isPresent();
	}
}
