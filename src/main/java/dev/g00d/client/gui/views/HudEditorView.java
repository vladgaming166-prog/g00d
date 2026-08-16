package dev.g00d.client.gui.views;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class HudEditorView {
	private int x;
	private int y;
	private int width;

	public void tick() {
		G00DClient.get().hud().setEditorOpen(true);
	}

	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int mouseX, int mouseY) {
		this.x = x;
		this.y = y;
		this.width = width;

		graphics.drawString(font, "HUD Editor", x, y, Theme.WHITE, false);
		graphics.drawString(font, "Drag HUD widgets in-world. Toggle visibility below.", x, y + 14, Theme.TEXT_DIM, false);

		int cy = y + 40;
		for (HudElement element : G00DClient.get().hud().getElements()) {
			boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= cy && mouseY <= cy + 20;
			GlassRenderer.roundedRect(graphics, x, cy, width, 20, 5,
				ColorUtil.withAlpha(Theme.NAVY, hovered ? 190 : 140));
			graphics.drawString(font, element.getName(), x + 8, cy + 6, Theme.TEXT, false);
			String state = element.isVisible() ? "ON" : "OFF";
			int color = element.isVisible() ? Theme.CYAN : Theme.TEXT_DIM;
			graphics.drawString(font, state, x + width - font.width(state) - 10, cy + 6, color, false);
			cy += 24;
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int cy = y + 40;
		for (HudElement element : G00DClient.get().hud().getElements()) {
			if (mouseX >= x && mouseX <= x + width && mouseY >= cy && mouseY <= cy + 20) {
				element.setVisible(!element.isVisible());
				return true;
			}
			cy += 24;
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		G00DClient.get().hud().mouseDragged(mouseX, mouseY, button);
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		G00DClient.get().hud().mouseReleased(mouseX, mouseY, button);
	}
}
