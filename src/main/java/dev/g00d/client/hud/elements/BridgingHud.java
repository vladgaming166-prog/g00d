package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class BridgingHud extends HudElement {
	public BridgingHud() {
		super("Bridging", 8, 400);
	}

	@Override
	public int getWidth() {
		return 110;
	}

	@Override
	public int getHeight() {
		return 28;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		if (client.player == null) {
			return;
		}
		int blocks = 0;
		for (int i = 0; i < client.player.getInventory().getContainerSize(); i++) {
			ItemStack stack = client.player.getInventory().getItem(i);
			if (stack.getItem() instanceof BlockItem) {
				blocks += stack.getCount();
			}
		}
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), getHeight(), 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Blocks: " + blocks, x + 8, y + 5, Theme.TEXT, false);
		boolean bridging = client.player.getMainHandItem().getItem() instanceof BlockItem
			|| client.player.getOffhandItem().getItem() instanceof BlockItem;
		graphics.drawString(client.font, bridging ? "Ready" : "Idle", x + 8, y + 15,
			bridging ? Theme.CYAN : Theme.TEXT_DIM, false);
	}
}
