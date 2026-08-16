package dev.g00d.client.gui.views;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class HudEditorView {
	private int x;
	private int y;
	private int width;
	private HudElement selected;

	public void tick() {
		G00DClient.get().hud().setEditorOpen(true);
	}

	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int mouseX, int mouseY) {
		this.x = x;
		this.y = y;
		this.width = width;

		graphics.drawString(font, "Edit HUD", x, y, Theme.WHITE, false);
		graphics.drawString(font, "Toggle · drag in-world · adjust scale & opacity", x, y + 14, Theme.TEXT_DIM, false);
		graphics.drawString(font, "Default: FPS + Keystrokes only", x, y + 28, Theme.TEXT_DIM, false);

		int cy = y + 48;
		for (HudElement element : G00DClient.get().hud().getElements()) {
			boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= cy && mouseY <= cy + 36;
			boolean sel = selected == element;
			GlassRenderer.panel(graphics, x, cy, width, 36,
				sel || hovered ? Theme.CARD_BG_ON : Theme.CARD_BG, Theme.BORDER);

			graphics.drawString(font, element.getName(), x + 10, cy + 6, Theme.TEXT, false);
			String state = element.isVisible() ? "ON" : "OFF";
			graphics.drawString(font, state, x + width - font.width(state) - 12, cy + 6,
				element.isVisible() ? Theme.CYAN : Theme.TEXT_DIM, false);

			graphics.drawString(font,
				String.format("Scale %.1f  Opacity %.0f%%", element.getScale(), element.getOpacity() * 100f),
				x + 10, cy + 20, Theme.TEXT_DIM, false);
			cy += 42;
		}

		if (selected != null) {
			cy += 4;
			graphics.drawString(font, "Selected: " + selected.getName(), x, cy, Theme.WHITE, false);
			cy += 16;
			drawButton(graphics, font, x, cy, 90, 20, "Scale -", mouseX, mouseY);
			drawButton(graphics, font, x + 98, cy, 90, 20, "Scale +", mouseX, mouseY);
			drawButton(graphics, font, x + 196, cy, 90, 20, "Opacity -", mouseX, mouseY);
			drawButton(graphics, font, x + 294, cy, 90, 20, "Opacity +", mouseX, mouseY);
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Prefer in-world HUD drag when clicking widgets
		if (G00DClient.get().hud().mouseClicked(mouseX, mouseY, button)) {
			return true;
		}

		int cy = y + 48;
		for (HudElement element : G00DClient.get().hud().getElements()) {
			if (mouseX >= x && mouseX <= x + width && mouseY >= cy && mouseY <= cy + 36) {
				// Left half / name area selects; right edge toggles
				if (mouseX > x + width - 50) {
					element.setVisible(!element.isVisible());
				} else {
					selected = element;
				}
				return true;
			}
			cy += 42;
		}

		if (selected != null) {
			cy = y + 48 + G00DClient.get().hud().getElements().size() * 42 + 20;
			if (hit(mouseX, mouseY, x, cy, 90, 20)) {
				selected.setScale(selected.getScale() - 0.1f);
				return true;
			}
			if (hit(mouseX, mouseY, x + 98, cy, 90, 20)) {
				selected.setScale(selected.getScale() + 0.1f);
				return true;
			}
			if (hit(mouseX, mouseY, x + 196, cy, 90, 20)) {
				selected.setOpacity(selected.getOpacity() - 0.1f);
				return true;
			}
			if (hit(mouseX, mouseY, x + 294, cy, 90, 20)) {
				selected.setOpacity(selected.getOpacity() + 0.1f);
				return true;
			}
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		G00DClient.get().hud().mouseDragged(mouseX, mouseY, button);
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		G00DClient.get().hud().mouseReleased(mouseX, mouseY, button);
	}

	private static void drawButton(GuiGraphics graphics, Font font, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
		GlassRenderer.panel(graphics, x, y, w, h, hovered ? Theme.CARD_BG_ON : Theme.CARD_BG, Theme.BORDER);
		graphics.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, Theme.TEXT, false);
	}

	private static boolean hit(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx <= x + w && my >= y && my <= y + h;
	}
}
