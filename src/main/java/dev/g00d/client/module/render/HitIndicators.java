package dev.g00d.client.module.render;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.ColorSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

public final class HitIndicators extends Module {
	private final ColorSetting color = addSetting(new ColorSetting("Color", "Hit flash color", ARGB.color(180, 255, 255, 255)));
	private long lastHit;

	public HitIndicators() {
		super("Hit Indicators", "Flash crosshair on successful hits", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		if (client.crosshairPickEntity != null && client.options.keyAttack.isDown()) {
			lastHit = System.currentTimeMillis();
		}
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		if (System.currentTimeMillis() - lastHit > 150) return;
		Minecraft client = Minecraft.getInstance();
		int cx = client.getWindow().getGuiScaledWidth() / 2;
		int cy = client.getWindow().getGuiScaledHeight() / 2;
		graphics.fill(cx - 8, cy - 1, cx + 8, cy + 1, color.getArgb());
		graphics.fill(cx - 1, cy - 8, cx + 1, cy + 8, color.getArgb());
	}
}
