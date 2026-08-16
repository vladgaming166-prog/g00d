package dev.g00d.client.module.bridging;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.util.CpsTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class BridgingCps extends Module {
	public BridgingCps() {
		super("Bridging CPS", "Show placement CPS while bridging", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		if (client.options.keyUse.isDown()) {
			CpsTracker.get().registerRightClick();
		}
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		GlassRenderer.hudPanel(graphics, 8, 460, 100, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "B-CPS " + CpsTracker.get().getRightCps(), 14, 465, Theme.CYAN, false);
	}
}
