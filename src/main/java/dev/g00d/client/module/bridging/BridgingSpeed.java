package dev.g00d.client.module.bridging;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class BridgingSpeed extends Module {
	public BridgingSpeed() {
		super("Bridging Speed", "Show horizontal bridging speed", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		double speed = client.player.getDeltaMovement().horizontalDistance() * 20.0;
		GlassRenderer.hudPanel(graphics, 8, 480, 110, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, String.format("Speed %.1f", speed), 14, 485, Theme.TEXT, false);
	}
}
