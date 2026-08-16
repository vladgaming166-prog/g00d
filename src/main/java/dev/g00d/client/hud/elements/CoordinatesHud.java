package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class CoordinatesHud extends HudElement {
	public CoordinatesHud() {
		super("Coordinates", 8, 74);
	}

	@Override
	public int getWidth() {
		return 150;
	}

	@Override
	public int getHeight() {
		return 18;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		if (client.player == null) {
			return;
		}
		String text = String.format("XYZ %.1f %.1f %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
		int x = (int) getX();
		int y = (int) getY();
		int width = Math.max(getWidth(), client.font.width(text) + 14);
		GlassRenderer.frostedPanel(graphics, x, y, width, getHeight(), 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, text, x + 7, y + 5, Theme.TEXT, false);
	}
}
