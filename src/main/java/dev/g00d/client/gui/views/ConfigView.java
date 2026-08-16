package dev.g00d.client.gui.views;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class ConfigView {
	private int x;
	private int y;

	public void tick() {
	}

	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int mouseX, int mouseY) {
		this.x = x;
		this.y = y;

		graphics.drawString(font, "Configuration", x, y, Theme.WHITE, false);
		graphics.drawString(font, "Persist modules, HUD layout, and theme to disk.", x, y + 14, Theme.TEXT_DIM, false);
		graphics.drawString(font, "Path: config/g00d-client/config.json", x, y + 34, Theme.TEXT_DIM, false);

		drawButton(graphics, font, x, y + 70, 120, 24, "Save", mouseX, mouseY);
		drawButton(graphics, font, x + 132, y + 70, 120, 24, "Load", mouseX, mouseY);
		drawButton(graphics, font, x + 264, y + 70, 120, 24, "Reset", mouseX, mouseY);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (hit(mouseX, mouseY, x, y + 70, 120, 24)) {
			G00DClient.get().config().save();
			return true;
		}
		if (hit(mouseX, mouseY, x + 132, y + 70, 120, 24)) {
			G00DClient.get().config().load();
			return true;
		}
		if (hit(mouseX, mouseY, x + 264, y + 70, 120, 24)) {
			G00DClient.get().config().reset();
			return true;
		}
		return false;
	}

	private static void drawButton(GuiGraphics graphics, Font font, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
		GlassRenderer.roundedRect(graphics, x, y, w, h, 6, ColorUtil.withAlpha(Theme.NAVY, hovered ? 200 : 150));
		GlassRenderer.roundedBorder(graphics, x, y, w, h, 6, Theme.BORDER, 1);
		graphics.drawString(font, label, x + (w - font.width(label)) / 2, y + 8, Theme.TEXT, false);
	}

	private static boolean hit(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}
}
