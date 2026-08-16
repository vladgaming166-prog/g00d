package dev.g00d.client.module.render;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class DirectionHud extends Module {
	public DirectionHud() {
		super("Direction HUD", "Show facing direction", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		String dir = client.player.getDirection().getSerializedName().toUpperCase();
		int yaw = Math.floorMod(Math.round(client.player.getYRot()), 360);
		int x = client.getWindow().getGuiScaledWidth() / 2 - 40;
		int y = 8;
		GlassRenderer.hudPanel(graphics, x, y, 80, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, dir + " " + yaw, x + 10, y + 5, Theme.CYAN, false);
	}
}
