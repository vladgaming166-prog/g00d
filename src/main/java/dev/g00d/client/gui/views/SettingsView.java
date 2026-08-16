package dev.g00d.client.gui.views;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class SettingsView {
	private int x;
	private int y;
	private int width;

	public void tick() {
	}

	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int mouseX, int mouseY) {
		this.x = x;
		this.y = y;
		this.width = width;

		graphics.drawString(font, "Performance & Glass", x, y, Theme.WHITE, false);
		graphics.drawString(font, "FPS first. Visual effects scale with these settings.", x, y + 14, Theme.TEXT_DIM, false);

		int cy = y + 40;
		cy = drawToggleRow(graphics, font, x, cy, width, "Performance Mode", Theme.performanceMode, mouseX, mouseY);
		cy = drawCycleRow(graphics, font, x, cy, width, "Glass Blur", Theme.glassBlur.name(), mouseX, mouseY);

		cy += 8;
		graphics.drawString(font, "GUI Scale: " + String.format("%.2f", Theme.guiScale), x, cy, Theme.TEXT, false);
		cy += 16;
		GlassRenderer.panel(graphics, x, cy, width, 8, Theme.NAVY, 0);
		float t = (Theme.guiScale - 0.75f) / 0.75f;
		int fill = Math.max(6, (int) (width * Mth.clamp(t, 0.0f, 1.0f)));
		GlassRenderer.panel(graphics, x, cy, fill, 8, Theme.CYAN, 0);
		cy += 24;

		drawButton(graphics, font, x, cy, 110, 22, "Smaller", mouseX, mouseY);
		drawButton(graphics, font, x + 120, cy, 110, 22, "Larger", mouseX, mouseY);
		drawButton(graphics, font, x + 240, cy, 110, 22, "Reset", mouseX, mouseY);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int cy = y + 40;
		if (hit(mouseX, mouseY, x, cy, width, 22)) {
			Theme.performanceMode = !Theme.performanceMode;
			return true;
		}
		cy += 28;
		if (hit(mouseX, mouseY, x, cy, width, 22)) {
			Theme.GlassBlur[] values = Theme.GlassBlur.values();
			int idx = (Theme.glassBlur.ordinal() + 1) % values.length;
			Theme.glassBlur = values[idx];
			return true;
		}
		cy += 28 + 8 + 16;
		int scaleY = cy;
		cy += 24;
		if (hit(mouseX, mouseY, x, cy, 110, 22)) {
			setScale(Theme.guiScale - 0.05f);
			return true;
		}
		if (hit(mouseX, mouseY, x + 120, cy, 110, 22)) {
			setScale(Theme.guiScale + 0.05f);
			return true;
		}
		if (hit(mouseX, mouseY, x + 240, cy, 110, 22)) {
			setScale(1.0f);
			return true;
		}
		if (mouseX >= x && mouseX <= x + width && mouseY >= scaleY - 4 && mouseY <= scaleY + 12) {
			float t = (float) ((mouseX - x) / (double) Math.max(1, width));
			setScale(0.75f + t * 0.75f);
			return true;
		}
		return false;
	}

	private int drawToggleRow(GuiGraphics graphics, Font font, int x, int y, int width, String label, boolean on, int mx, int my) {
		boolean hovered = hit(mx, my, x, y, width, 22);
		GlassRenderer.panel(graphics, x, y, width, 22, hovered ? Theme.CARD_BG_ON : Theme.CARD_BG, Theme.BORDER);
		graphics.drawString(font, label, x + 10, y + 7, Theme.TEXT, false);
		graphics.drawString(font, on ? "ON" : "OFF", x + width - font.width(on ? "ON" : "OFF") - 12, y + 7,
			on ? Theme.CYAN : Theme.TEXT_DIM, false);
		return y + 28;
	}

	private int drawCycleRow(GuiGraphics graphics, Font font, int x, int y, int width, String label, String value, int mx, int my) {
		boolean hovered = hit(mx, my, x, y, width, 22);
		GlassRenderer.panel(graphics, x, y, width, 22, hovered ? Theme.CARD_BG_ON : Theme.CARD_BG, Theme.BORDER);
		graphics.drawString(font, label, x + 10, y + 7, Theme.TEXT, false);
		graphics.drawString(font, value, x + width - font.width(value) - 12, y + 7, Theme.CYAN, false);
		return y + 28;
	}

	private void setScale(float value) {
		float clamped = Mth.clamp(value, 0.75f, 1.5f);
		Theme.guiScale = clamped;
		G00DClient.get().config().setGuiScale(clamped);
	}

	private static void drawButton(GuiGraphics graphics, Font font, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
		GlassRenderer.panel(graphics, x, y, w, h, hovered ? Theme.CARD_BG_ON : Theme.CARD_BG, Theme.BORDER);
		graphics.drawString(font, label, x + (w - font.width(label)) / 2, y + 7, Theme.TEXT, false);
	}

	private static boolean hit(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}
}
