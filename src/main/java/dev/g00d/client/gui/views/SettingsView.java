package dev.g00d.client.gui.views;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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

		float scale = Theme.guiScale;
		graphics.drawString(font, "Interface Settings", x, y, Theme.WHITE, false);
		graphics.drawString(font, "Adjust the liquid glass control deck scale.", x, y + 14, Theme.TEXT_DIM, false);
		graphics.drawString(font, "GUI Scale: " + String.format("%.2f", scale), x, y + 42, Theme.TEXT, false);

		GlassRenderer.roundedRect(graphics, x, y + 58, width, 8, 4, ColorUtil.withAlpha(Theme.NAVY, 200));
		float t = (scale - 0.75f) / 0.75f;
		int fill = Math.max(6, (int) (width * Mth.clamp(t, 0.0f, 1.0f)));
		GlassRenderer.roundedRect(graphics, x, y + 58, fill, 8, 4, ColorUtil.withAlpha(Theme.CYAN, 220));

		drawButton(graphics, font, x, y + 90, 110, 22, "Smaller", mouseX, mouseY);
		drawButton(graphics, font, x + 120, y + 90, 110, 22, "Larger", mouseX, mouseY);
		drawButton(graphics, font, x + 240, y + 90, 110, 22, "Reset Scale", mouseX, mouseY);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (hit(mouseX, mouseY, x, y + 90, 110, 22)) {
			setScale(Theme.guiScale - 0.05f);
			return true;
		}
		if (hit(mouseX, mouseY, x + 120, y + 90, 110, 22)) {
			setScale(Theme.guiScale + 0.05f);
			return true;
		}
		if (hit(mouseX, mouseY, x + 240, y + 90, 110, 22)) {
			setScale(1.0f);
			return true;
		}
		if (mouseX >= x && mouseX <= x + width && mouseY >= y + 54 && mouseY <= y + 70) {
			float t = (float) ((mouseX - x) / (double) Math.max(1, width));
			setScale(0.75f + t * 0.75f);
			return true;
		}
		return false;
	}

	private void setScale(float value) {
		float clamped = Mth.clamp(value, 0.75f, 1.5f);
		Theme.guiScale = clamped;
		G00DClient.get().config().setGuiScale(clamped);
	}

	private static void drawButton(GuiGraphics graphics, Font font, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
		GlassRenderer.roundedRect(graphics, x, y, w, h, 6, ColorUtil.withAlpha(Theme.NAVY, hovered ? 200 : 150));
		GlassRenderer.roundedBorder(graphics, x, y, w, h, 6, Theme.BORDER, 1);
		graphics.drawString(font, label, x + (w - font.width(label)) / 2, y + 7, Theme.TEXT, false);
	}

	private static boolean hit(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}
}
