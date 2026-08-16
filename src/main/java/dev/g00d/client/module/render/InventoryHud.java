package dev.g00d.client.module.render;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class InventoryHud extends Module {
	public InventoryHud() {
		super("Inventory HUD", "Show hotbar item names", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		ItemStack stack = client.player.getMainHandItem();
		if (stack.isEmpty()) return;
		String name = stack.getHoverName().getString();
		int w = client.font.width(name) + 16;
		int x = client.getWindow().getGuiScaledWidth() / 2 - w / 2;
		int y = client.getWindow().getGuiScaledHeight() - 60;
		GlassRenderer.hudPanel(graphics, x, y, w, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, name, x + 8, y + 5, Theme.TEXT, false);
	}
}
