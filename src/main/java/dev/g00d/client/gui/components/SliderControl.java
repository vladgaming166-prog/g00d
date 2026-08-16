package dev.g00d.client.gui.components;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public final class SliderControl {
	private final NumberSetting setting;
	private int x;
	private int y;
	private int width;
	private boolean dragging;

	public SliderControl(NumberSetting setting) {
		this.setting = setting;
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public int getHeight() {
		return 28;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		String label = setting.getName() + ": " + format(setting.getValue());
		graphics.drawString(font, label, x, y, Theme.TEXT, false);
		int trackY = y + 14;
		int trackH = 6;
		GlassRenderer.roundedRect(graphics, x, trackY, width, trackH, 3, ColorUtil.withAlpha(Theme.NAVY, 200));
		float t = (float) ((setting.getValue() - setting.getMin()) / (setting.getMax() - setting.getMin()));
		int fillW = Math.max(4, (int) (width * Mth.clamp(t, 0.0f, 1.0f)));
		GlassRenderer.roundedRect(graphics, x, trackY, fillW, trackH, 3, ColorUtil.withAlpha(Theme.CYAN, 220));
		GlassRenderer.roundedRect(graphics, x + fillW - 5, trackY - 3, 10, 12, 4, Theme.WHITE);
	}

	public boolean mouseClicked(double mouseX, double mouseY) {
		if (mouseX >= x && mouseX <= x + width && mouseY >= y + 10 && mouseY <= y + 24) {
			dragging = true;
			update(mouseX);
			return true;
		}
		return false;
	}

	public void mouseDragged(double mouseX) {
		if (dragging) {
			update(mouseX);
		}
	}

	public void mouseReleased() {
		dragging = false;
	}

	private void update(double mouseX) {
		float t = (float) ((mouseX - x) / (double) width);
		t = Mth.clamp(t, 0.0f, 1.0f);
		double value = setting.getMin() + (setting.getMax() - setting.getMin()) * t;
		setting.setValue(value);
	}

	private static String format(double value) {
		if (Math.abs(value - Math.rint(value)) < 0.0001) {
			return Integer.toString((int) Math.rint(value));
		}
		return String.format("%.2f", value);
	}
}
