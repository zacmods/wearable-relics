package com.zacmods.wearablerelics.client;

import com.zacmods.wearablerelics.WearableRelics;
import com.zacmods.wearablerelics.menu.RelicsMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** The Relics panel: Necklace and Pendant slots above the inventory, laid out like a hopper. */
public class RelicsScreen extends AbstractContainerScreen<RelicsMenu> {
	private static final Identifier TEXTURE = WearableRelics.id("textures/gui/container/relics.png");

	public RelicsScreen(RelicsMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageHeight = 133;
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}
}
