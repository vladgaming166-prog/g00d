package dev.g00d.client.module.bridging;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

public final class TimingIndicator extends Module {
	public TimingIndicator() {
		super("Timing Indicator", "Visual place-timing metronome", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		long delay = PlacementDelay.getDelayMs();
		float phase = (System.currentTimeMillis() % Math.max(1, delay)) / (float) Math.max(1, delay);
		int w = 80;
		int x = client.getWindow().getGuiScaledWidth() / 2 - w / 2;
		int y = client.getWindow().getGuiScaledHeight() / 2 + 40;
		GlassRenderer.roundedRect(graphics, x, y, w, 4, 2, ARGB.color(160, 20, 20, 20));
		GlassRenderer.roundedRect(graphics, x, y, (int) (w * phase), 4, 2, Theme.CYAN);
	}
}
