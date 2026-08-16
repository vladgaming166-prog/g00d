package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.util.CpsTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class CpsHud extends HudElement {
	public CpsHud() {
		super("CPS", 8, 30);
	}

	@Override
	public int getWidth() {
		return 86;
	}

	@Override
	public int getHeight() {
		return 18;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		int x = (int) getX();
		int y = (int) getY();
		String text = "CPS " + CpsTracker.get().getLeftCps() + " | " + CpsTracker.get().getRightCps();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), getHeight(), 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, text, x + 6, y + 5, Theme.TEXT, false);
	}
}
