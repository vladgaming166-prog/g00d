package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class FpsHud extends HudElement {
	private static final long UPDATE_INTERVAL_MS = 250L;

	private int cachedFps = 0;
	private String cachedText = "0 FPS";
	private long lastUpdateMs;

	public FpsHud() {
		super("FPS", 8, 8, true);
	}

	@Override
	public int getWidth() {
		return 58;
	}

	@Override
	public int getHeight() {
		return 16;
	}

	@Override
	public void tick(Minecraft client) {
		long now = System.currentTimeMillis();
		if (now - lastUpdateMs < UPDATE_INTERVAL_MS) {
			return;
		}
		lastUpdateMs = now;
		int fps = client.getFps();
		if (fps != cachedFps) {
			cachedFps = fps;
			cachedText = fps + " FPS";
		}
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		int x = (int) getX();
		int y = (int) getY();
		int w = getWidth();
		int h = getHeight();
		GlassRenderer.hudPanel(graphics, x, y, w, h, applyOpacity(Theme.PANEL_BG_SOLID), applyOpacity(Theme.BORDER));
		graphics.drawString(client.font, cachedText, x + 6, y + 4, applyOpacity(Theme.CYAN), false);
		if (isDragging()) {
			GlassRenderer.borderRect(graphics, x - 1, y - 1, w + 2, h + 2, Theme.ACCENT);
		}
	}
}
