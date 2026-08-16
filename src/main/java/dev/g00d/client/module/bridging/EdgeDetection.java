package dev.g00d.client.module.bridging;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class EdgeDetection extends Module {
	private boolean edge;

	public EdgeDetection() {
		super("Edge Detection", "Detect and display block edges", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		edge = BridgingController.isNearEdge(client);
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		GlassRenderer.hudPanel(graphics, 8, 420, 90, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, edge ? "EDGE" : "SAFE", 16, 425, edge ? 0xFF5555 : Theme.CYAN, false);
	}
}
