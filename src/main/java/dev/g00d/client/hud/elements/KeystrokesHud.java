package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

public final class KeystrokesHud extends HudElement {
	public KeystrokesHud() {
		super("Keystrokes", 8, 100);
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
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		int x = (int) getX();
		int y = (int) getY();
		long window = client.getWindow().handle();
		drawKey(graphics, client, x + 26, y, "W", isDown(window, GLFW.GLFW_KEY_W));
		drawKey(graphics, client, x, y + 26, "A", isDown(window, GLFW.GLFW_KEY_A));
		drawKey(graphics, client, x + 26, y + 26, "S", isDown(window, GLFW.GLFW_KEY_S));
		drawKey(graphics, client, x + 52, y + 26, "D", isDown(window, GLFW.GLFW_KEY_D));
		drawKey(graphics, client, x, y + 52, "LMB", client.mouseHandler.isLeftPressed());
		drawKey(graphics, client, x + 38, y + 52, "RMB", client.mouseHandler.isRightPressed());
	}

	private static void drawKey(GuiGraphics graphics, Minecraft client, int x, int y, String label, boolean down) {
		int w = label.length() > 1 ? 36 : 22;
		int fill = down ? ColorUtil.withAlpha(Theme.CYAN, 160) : Theme.PANEL_BG;
		GlassRenderer.frostedPanel(graphics, x, y, w, 22, 4, fill, Theme.BORDER);
		graphics.drawString(client.font, label, x + (w - client.font.width(label)) / 2, y + 7, Theme.TEXT, false);
	}

	private static boolean isDown(long window, int key) {
		return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
	}
}
