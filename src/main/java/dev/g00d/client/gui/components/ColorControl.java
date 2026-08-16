package dev.g00d.client.gui.components;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.setting.ColorSetting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;

public final class ColorControl {
	private final ColorSetting setting;
	private int x;
	private int y;
	private int width;

	public ColorControl(ColorSetting setting) {
		this.setting = setting;
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public int getHeight() {
		return 22;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		graphics.drawString(font, setting.getName(), x, y + 6, Theme.TEXT, false);
		int swatch = 18;
		int sx = x + width - swatch;
		GlassRenderer.roundedRect(graphics, sx, y, swatch, swatch, 4, setting.getArgb());
		GlassRenderer.roundedBorder(graphics, sx, y, swatch, swatch, 4, Theme.BORDER, 1);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int sx = x + width - 18;
		if (mouseX >= sx && mouseX <= x + width && mouseY >= y && mouseY <= y + 18) {
			int color = setting.getArgb();
			int r = ARGB.red(color);
			int g = ARGB.green(color);
			int b = ARGB.blue(color);
			int a = ARGB.alpha(color);
			if (button == 1) {
				setting.reset();
			} else {
				// Cycle hue lightly for quick editing without a full picker.
				int nr = MthWrap(g);
				int ng = MthWrap(b);
				int nb = MthWrap(r);
				setting.set(ARGB.color(a, nr, ng, nb));
			}
			return true;
		}
		return false;
	}

	private static int MthWrap(int channel) {
		return (channel + 40) % 256;
	}
}
