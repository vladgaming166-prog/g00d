package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class KeystrokesHud extends HudElement {
	private static final String[] LABELS = {"W", "A", "S", "D", "LMB", "RMB"};
	private static final int[] KEYS = {
		GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_D, -1, -2
	};
	private static final int[] OX = {26, 0, 26, 52, 0, 38};
	private static final int[] OY = {0, 26, 26, 26, 52, 52};
	private static final int[] WW = {22, 22, 22, 22, 36, 36};

	private final boolean[] down = new boolean[6];
	private boolean dirty = true;

	public KeystrokesHud() {
		super("Keystrokes", 8, 100, true);
	}

	@Override
	public int getWidth() {
		return 74;
	}

	@Override
	public int getHeight() {
		return 74;
	}

	@Override
	public void tick(Minecraft client) {
		long window = client.getWindow().handle();
		boolean changed = false;
		for (int i = 0; i < 6; i++) {
			boolean state;
			if (KEYS[i] == -1) {
				state = client.mouseHandler.isLeftPressed();
			} else if (KEYS[i] == -2) {
				state = client.mouseHandler.isRightPressed();
			} else {
				state = GLFW.glfwGetKey(window, KEYS[i]) == GLFW.GLFW_PRESS;
			}
			if (state != down[i]) {
				down[i] = state;
				changed = true;
			}
		}
		if (changed) {
			dirty = true;
		}
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		int baseX = (int) getX();
		int baseY = (int) getY();
		for (int i = 0; i < 6; i++) {
			int x = baseX + OX[i];
			int y = baseY + OY[i];
			int w = WW[i];
			int fill = down[i]
				? applyOpacity(Theme.ACCENT & 0x00FFFFFF | 0xA0000000)
				: applyOpacity(Theme.PANEL_BG_SOLID);
			GlassRenderer.hudPanel(graphics, x, y, w, 22, fill, applyOpacity(Theme.BORDER));
			int tw = client.font.width(LABELS[i]);
			graphics.drawString(client.font, LABELS[i], x + (w - tw) / 2, y + 7, applyOpacity(Theme.TEXT), false);
		}
		if (isDragging()) {
			GlassRenderer.borderRect(graphics, baseX - 1, baseY - 1, getWidth() + 2, getHeight() + 2, Theme.ACCENT);
		}
		dirty = false;
	}
}
