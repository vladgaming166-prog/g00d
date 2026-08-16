package dev.g00d.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class RenderUtil {
	private RenderUtil() {
	}

	public static void fill(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
		graphics.fill(x1, y1, x2, y2, color);
	}

	public static void fillGradient(GuiGraphics graphics, int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
		graphics.fillGradient(x1, y1, x2, y2, colorFrom, colorTo);
	}

	public static void drawText(GuiGraphics graphics, String text, int x, int y, int color, boolean shadow) {
		Font font = Minecraft.getInstance().font;
		graphics.drawString(font, text, x, y, color, shadow);
	}

	public static void drawText(GuiGraphics graphics, Component text, int x, int y, int color, boolean shadow) {
		Font font = Minecraft.getInstance().font;
		graphics.drawString(font, text, x, y, color, shadow);
	}

	public static int textWidth(String text) {
		return Minecraft.getInstance().font.width(text);
	}

	public static void scissor(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.enableScissor(x, y, x + width, y + height);
	}

	public static void disableScissor(GuiGraphics graphics) {
		graphics.disableScissor();
	}
}
