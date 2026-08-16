package dev.g00d.client.gui.components;

import com.mojang.blaze3d.platform.InputConstants;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.setting.KeybindSetting;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class KeybindControl {
	private final KeybindSetting setting;
	private boolean listening;
	private int x;
	private int y;
	private int width;

	public KeybindControl(KeybindSetting setting) {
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

	public boolean isListening() {
		return listening;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		graphics.drawString(font, setting.getName(), x, y + 6, Theme.TEXT, false);
		String label = listening ? "..." : keyName(setting.getKey());
		int boxW = Math.max(54, font.width(label) + 14);
		int bx = x + width - boxW;
		int fill = listening ? ColorUtil.withAlpha(Theme.CYAN, 100) : ColorUtil.withAlpha(Theme.NAVY, 180);
		GlassRenderer.roundedRect(graphics, bx, y, boxW, 18, 5, fill);
		GlassRenderer.roundedBorder(graphics, bx, y, boxW, 18, 5, Theme.BORDER, 1);
		graphics.drawString(font, label, bx + 7, y + 5, Theme.TEXT, false);
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int boxW = 70;
		int bx = x + width - boxW;
		if (mouseX >= bx && mouseX <= x + width && mouseY >= y && mouseY <= y + 18) {
			if (button == 1) {
				setting.clear();
				listening = false;
			} else {
				listening = !listening;
			}
			return true;
		}
		return false;
	}

	public boolean keyPressed(int keyCode) {
		if (!listening) {
			return false;
		}
		if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
			setting.clear();
		} else {
			setting.set(keyCode);
		}
		listening = false;
		return true;
	}

	private static String keyName(int key) {
		if (key == KeybindSetting.NONE || key == GLFW.GLFW_KEY_UNKNOWN) {
			return "NONE";
		}
		return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
	}
}
