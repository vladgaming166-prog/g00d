package dev.g00d.client.module.render;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

public final class Nametags extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Nametag range", 64.0, 8.0, 128.0, 1.0));
	private final BooleanSetting health = addSetting(new BooleanSetting("Health", "Show health", true));

	public Nametags() {
		super("Nametags", "Enhanced player nametag list", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) return;
		int y = 8;
		for (Player player : client.level.players()) {
			if (player == client.player) continue;
			if (client.player.distanceTo(player) > range.getValue()) continue;
			String text = player.getGameProfile().name();
			if (health.get()) text += " " + String.format("%.0f", player.getHealth());
			graphics.drawString(client.font, text, client.getWindow().getGuiScaledWidth() / 2 + 40, y, 0xFFFFFF, true);
			y += 10;
			if (y > 80) break;
		}
	}
}
