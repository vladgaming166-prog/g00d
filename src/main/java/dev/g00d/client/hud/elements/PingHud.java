package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PingHud extends HudElement {
	public PingHud() {
		super("Ping", 8, 52);
	}

	@Override
	public int getWidth() {
		return 70;
	}

	@Override
	public int getHeight() {
		return 18;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		int ping = 0;
		if (client.player != null && client.getConnection() != null) {
			PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
			if (info != null) {
				ping = info.getLatency();
			}
		}
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), getHeight(), 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, ping + " ms", x + 10, y + 5, Theme.CYAN, false);
	}
}
