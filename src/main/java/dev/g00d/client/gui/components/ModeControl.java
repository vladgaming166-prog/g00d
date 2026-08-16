package dev.g00d.client.gui.components;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.setting.EnumSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.Setting;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class ModeControl {
	private final Setting<?> setting;
	private int x;
	private int y;
	private int width;

	public ModeControl(Setting<?> setting) {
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
		String value = setting.get().toString();
		int boxW = Math.max(60, font.width(value) + 16);
		int bx = x + width - boxW;
		GlassRenderer.roundedRect(graphics, bx, y, boxW, 18, 5, ColorUtil.withAlpha(Theme.NAVY, 180));
		GlassRenderer.roundedBorder(graphics, bx, y, boxW, 18, 5, Theme.BORDER, 1);
		graphics.drawString(font, value, bx + 8, y + 5, Theme.CYAN, false);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + 18) {
			return false;
		}
		boolean forward = button != 1;
		if (setting instanceof ModeSetting modeSetting) {
			modeSetting.cycle(forward);
			return true;
		}
		if (setting instanceof EnumSetting<?> enumSetting) {
			enumSetting.cycle(forward);
			return true;
		}
		return false;
	}
}
