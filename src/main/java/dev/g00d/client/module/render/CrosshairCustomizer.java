package dev.g00d.client.module.render;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.ColorSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

public final class CrosshairCustomizer extends Module {
	private final NumberSetting size = addSetting(new NumberSetting("Size", "Crosshair arm length", 6.0, 2.0, 16.0, 1.0));
	private final NumberSetting gap = addSetting(new NumberSetting("Gap", "Center gap", 2.0, 0.0, 8.0, 1.0));
	private final ColorSetting color = addSetting(new ColorSetting("Color", "Crosshair color", ARGB.color(255, 255, 255, 255)));

	public CrosshairCustomizer() {
		super("Crosshair Customizer", "Draw a custom crosshair", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		int cx = client.getWindow().getGuiScaledWidth() / 2;
		int cy = client.getWindow().getGuiScaledHeight() / 2;
		int s = size.getInt();
		int g = gap.getInt();
		int c = color.getArgb();
		graphics.fill(cx - s - g, cy, cx - g, cy + 1, c);
		graphics.fill(cx + g, cy, cx + s + g, cy + 1, c);
		graphics.fill(cx, cy - s - g, cx + 1, cy - g, c);
		graphics.fill(cx, cy + g, cx + 1, cy + s + g, c);
	}
}
