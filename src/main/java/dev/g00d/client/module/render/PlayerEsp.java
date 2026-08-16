package dev.g00d.client.module.render;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ColorSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

public final class PlayerEsp extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "ESP range", 64.0, 8.0, 128.0, 1.0));
	private final ColorSetting color = addSetting(new ColorSetting("Color", "Player ESP color", ARGB.color(255, 255, 80, 80)));
	private final BooleanSetting ignoreFriends = addSetting(new BooleanSetting("Ignore Friends", "Skip friends", true));

	public PlayerEsp() {
		super("Player ESP", "List nearby players on HUD", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) return;
		int y = 180;
		GlassRenderer.hudPanel(graphics, client.getWindow().getGuiScaledWidth() - 130, y, 122, 70, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Players", client.getWindow().getGuiScaledWidth() - 122, y + 4, color.getArgb(), false);
		int row = 0;
		for (Player player : client.level.players()) {
			if (player == client.player) continue;
			if (ignoreFriends.get() && G00DClient.get() != null && G00DClient.get().friends().isFriend(player)) continue;
			if (client.player.distanceTo(player) > range.getValue()) continue;
			String line = player.getGameProfile().name() + " " + String.format("%.1f", client.player.distanceTo(player));
			graphics.drawString(client.font, line, client.getWindow().getGuiScaledWidth() - 122, y + 18 + row * 12, Theme.TEXT, false);
			row++;
			if (row >= 4) break;
		}
	}
}
