package dev.g00d.client.gui.components;

import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public final class BooleanControl {
	private final BooleanSetting setting;
	private final ToggleSwitch toggle = new ToggleSwitch();
	private int x;
	private int y;
	private int width;

	public BooleanControl(BooleanSetting setting) {
		this.setting = setting;
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
		toggle.setBounds(x + width - toggle.getWidth(), y);
	}

	public void tick() {
		toggle.setState(setting.get());
		toggle.tick();
	}

	public int getHeight() {
		return 18;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		graphics.drawString(font, setting.getName(), x, y + 4, Theme.TEXT, false);
		toggle.render(graphics);
	}

	public boolean mouseClicked(double mouseX, double mouseY) {
		if (toggle.mouseClicked(mouseX, mouseY)) {
			setting.toggle();
			return true;
		}
		return false;
	}
}
