package dev.g00d.client.gui.render;

import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class GlassRenderer {
	private GlassRenderer() {
	}

	public static void roundedRect(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}
		int r = Mth.clamp(radius, 0, Math.min(width, height) / 2);
		graphics.fill(x + r, y, x + width - r, y + height, color);
		graphics.fill(x, y + r, x + r, y + height - r, color);
		graphics.fill(x + width - r, y + r, x + width, y + height - r, color);
		fillCorner(graphics, x, y, r, color, 0);
		fillCorner(graphics, x + width - r, y, r, color, 1);
		fillCorner(graphics, x, y + height - r, r, color, 2);
		fillCorner(graphics, x + width - r, y + height - r, r, color, 3);
	}

	public static void roundedBorder(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color, int thickness) {
		int t = Math.max(1, thickness);
		roundedRect(graphics, x, y, width, t, Math.min(radius, t), color);
		roundedRect(graphics, x, y + height - t, width, t, Math.min(radius, t), color);
		roundedRect(graphics, x, y, t, height, Math.min(radius, t), color);
		roundedRect(graphics, x + width - t, y, t, height, Math.min(radius, t), color);
	}

	public static void gradientRect(GuiGraphics graphics, int x, int y, int width, int height, int top, int bottom) {
		graphics.fillGradient(x, y, x + width, y + height, top, bottom);
	}

	public static void softShadow(GuiGraphics graphics, int x, int y, int width, int height, int radius, int layers) {
		int count = Math.max(1, layers);
		for (int i = count; i >= 1; i--) {
			int expand = i;
			int alpha = Math.max(8, 40 / i);
			roundedRect(graphics, x - expand, y - expand + 1, width + expand * 2, height + expand * 2, radius + expand,
				ColorUtil.withAlpha(0x000000, alpha));
		}
	}

	public static void frostedPanel(GuiGraphics graphics, int x, int y, int width, int height, int radius, int fill, int border) {
		softShadow(graphics, x, y, width, height, radius, 3);
		roundedRect(graphics, x, y, width, height, radius, ColorUtil.withAlpha(fill, Math.min(255, ARGB.alpha(fill) + 20)));
		roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(0, radius - 1), fill);
		roundedRect(graphics, x + 2, y + 2, width - 4, Math.max(1, height / 3), Math.max(0, radius - 2),
			ColorUtil.withAlpha(0xFFFFFF, 18));
		roundedBorder(graphics, x, y, width, height, radius, border, 1);
	}

	public static void enableScissor(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.enableScissor(x, y, x + width, y + height);
	}

	public static void disableScissor(GuiGraphics graphics) {
		graphics.disableScissor();
	}

	private static void fillCorner(GuiGraphics graphics, int originX, int originY, int radius, int color, int corner) {
		if (radius <= 0) {
			return;
		}
		for (int dy = 0; dy < radius; dy++) {
			for (int dx = 0; dx < radius; dx++) {
				float cx;
				float cy;
				switch (corner) {
					case 0 -> {
						cx = radius - dx - 0.5f;
						cy = radius - dy - 0.5f;
					}
					case 1 -> {
						cx = dx + 0.5f;
						cy = radius - dy - 0.5f;
					}
					case 2 -> {
						cx = radius - dx - 0.5f;
						cy = dy + 0.5f;
					}
					default -> {
						cx = dx + 0.5f;
						cy = dy + 0.5f;
					}
				}
				if (cx * cx + cy * cy <= radius * radius) {
					graphics.fill(originX + dx, originY + dy, originX + dx + 1, originY + dy + 1, color);
				}
			}
		}
	}
}
