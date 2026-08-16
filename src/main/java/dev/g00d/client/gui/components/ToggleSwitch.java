package dev.g00d.client.gui.components;

import dev.g00d.client.gui.render.Animation;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;

public final class ToggleSwitch {
	private final Animation anim = new Animation(0.0f, 14.0f);
	private int x;
	private int y;
	private final int width = 34;
	private final int height = 16;

	public void setBounds(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public void setState(boolean enabled) {
		anim.setTarget(enabled ? 1.0f : 0.0f);
	}

	public void tick() {
		anim.update(1.0f);
	}

	public void render(GuiGraphics graphics) {
		float t = anim.get();
		int track = ColorUtil.lerp(t, ColorUtil.withAlpha(Theme.NAVY, 200), ColorUtil.withAlpha(Theme.CYAN, 180));
		GlassRenderer.roundedRect(graphics, x, y, width, height, height / 2, track);
		GlassRenderer.roundedBorder(graphics, x, y, width, height, height / 2, Theme.BORDER, 1);
		int knob = 12;
		int kx = x + 2 + (int) ((width - knob - 4) * t);
		GlassRenderer.roundedRect(graphics, kx, y + 2, knob, knob, knob / 2, Theme.WHITE);
	}

	public boolean mouseClicked(double mouseX, double mouseY) {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
}
