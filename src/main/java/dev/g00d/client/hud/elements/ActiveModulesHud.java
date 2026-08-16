package dev.g00d.client.hud.elements;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.module.Module;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public final class ActiveModulesHud extends HudElement {
	public ActiveModulesHud() {
		super("Active Modules", 8, 330);
	}

	@Override
	public int getWidth() {
		return 110;
	}

	@Override
	public int getHeight() {
		return 60;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		List<Module> enabled = G00DClient.get().modules().getEnabled();
		int rows = Math.max(1, Math.min(6, enabled.size()));
		int height = 16 + rows * 11;
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), height, 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Active", x + 8, y + 4, Theme.CYAN, false);
		int cy = y + 16;
		int count = 0;
		for (Module module : enabled) {
			if (count++ >= 6) {
				break;
			}
			graphics.drawString(client.font, module.getName(), x + 8, cy, Theme.TEXT, false);
			cy += 11;
		}
		if (enabled.isEmpty()) {
			graphics.drawString(client.font, "None", x + 8, y + 18, Theme.TEXT_DIM, false);
		}
	}
}
