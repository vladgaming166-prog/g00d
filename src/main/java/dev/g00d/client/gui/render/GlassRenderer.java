package dev.g00d.client.gui.render;

import dev.g00d.client.gui.theme.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * High-performance glass drawing.
 * Corners use O(r) horizontal spans (never per-pixel fills).
 * HUD/performance paths use plain fills with optional 1px borders.
 */
public final class GlassRenderer {
	private static final int MAX_RADIUS = 24;
	/** Precomputed inset for each row of a quarter-circle: spans[r][row] = pixels to skip from outer edge. */
	private static final int[][] CORNER_INSET = new int[MAX_RADIUS + 1][];

	static {
		for (int r = 0; r <= MAX_RADIUS; r++) {
			CORNER_INSET[r] = new int[Math.max(1, r)];
			for (int i = 0; i < r; i++) {
				float y = r - i - 0.5f;
				float x = (float) Math.sqrt(Math.max(0.0, (double) r * r - y * y));
				CORNER_INSET[r][i] = Mth.clamp(r - (int) Math.ceil(x), 0, r);
			}
		}
	}

	private GlassRenderer() {
	}

	/** Fastest panel: fill + optional border. Prefer for HUD and dense card grids. */
	public static void panel(GuiGraphics graphics, int x, int y, int width, int height, int fill, int border) {
		if (width <= 0 || height <= 0) {
			return;
		}
		graphics.fill(x, y, x + width, y + height, fill);
		if (ARGB.alpha(border) > 0) {
			borderRect(graphics, x, y, width, height, border);
		}
	}

	/** Alias used by HUD — never does shadows/blur/multi-layer glass. */
	public static void hudPanel(GuiGraphics graphics, int x, int y, int width, int height, int fill, int border) {
		panel(graphics, x, y, width, height, fill, border);
	}

	public static void roundedRect(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}
		if (Theme.performanceMode || radius <= 0) {
			graphics.fill(x, y, x + width, y + height, color);
			return;
		}
		int r = Mth.clamp(radius, 0, Math.min(MAX_RADIUS, Math.min(width, height) / 2));
		if (r <= 1) {
			graphics.fill(x, y, x + width, y + height, color);
			return;
		}
		// Center + sides
		graphics.fill(x + r, y, x + width - r, y + height, color);
		graphics.fill(x, y + r, x + r, y + height - r, color);
		graphics.fill(x + width - r, y + r, x + width, y + height - r, color);
		fillCornersSpan(graphics, x, y, width, height, r, color);
	}

	public static void roundedBorder(GuiGraphics graphics, int x, int y, int width, int height, int radius, int color, int thickness) {
		int t = Math.max(1, thickness);
		if (Theme.performanceMode || radius <= 1) {
			for (int i = 0; i < t; i++) {
				borderRect(graphics, x + i, y + i, width - i * 2, height - i * 2, color);
			}
			return;
		}
		// Cheap border: four strips (no recursive roundedRect)
		graphics.fill(x + radius, y, x + width - radius, y + t, color);
		graphics.fill(x + radius, y + height - t, x + width - radius, y + height, color);
		graphics.fill(x, y + radius, x + t, y + height - radius, color);
		graphics.fill(x + width - t, y + radius, x + width, y + height - radius, color);
		// Approximate corner arcs with short fills
		int r = Mth.clamp(radius, 0, MAX_RADIUS);
		int[] inset = CORNER_INSET[r];
		for (int i = 0; i < r; i++) {
			int d = inset[i];
			int len = Math.min(t, r - d);
			if (len <= 0) continue;
			graphics.fill(x + d, y + i, x + d + len, y + i + 1, color);
			graphics.fill(x + width - d - len, y + i, x + width - d, y + i + 1, color);
			graphics.fill(x + d, y + height - i - 1, x + d + len, y + height - i, color);
			graphics.fill(x + width - d - len, y + height - i - 1, x + width - d, y + height - i, color);
		}
	}

	public static void gradientRect(GuiGraphics graphics, int x, int y, int width, int height, int top, int bottom) {
		graphics.fillGradient(x, y, x + width, y + height, top, bottom);
	}

	public static void softShadow(GuiGraphics graphics, int x, int y, int width, int height, int radius, int layers) {
		if (Theme.performanceMode || Theme.glassBlur == Theme.GlassBlur.OFF || layers <= 0) {
			return;
		}
		int count = Theme.glassBlur == Theme.GlassBlur.LOW ? 1 : Math.min(layers, Theme.glassBlur == Theme.GlassBlur.MEDIUM ? 2 : 3);
		for (int i = count; i >= 1; i--) {
			int expand = i;
			int alpha = Math.max(6, 28 / i);
			// Plain expanded fill — never rounded (shadow does not need corner precision)
			graphics.fill(x - expand, y - expand + 1, x + width + expand, y + height + expand + 1, ARGB.color(alpha, 0, 0, 0));
		}
	}

	/**
	 * Frosted / liquid-glass panel. Cost scales with {@link Theme#glassBlur} and {@link Theme#performanceMode}.
	 */
	public static void frostedPanel(GuiGraphics graphics, int x, int y, int width, int height, int radius, int fill, int border) {
		if (width <= 0 || height <= 0) {
			return;
		}
		if (Theme.performanceMode || Theme.glassBlur == Theme.GlassBlur.OFF) {
			panel(graphics, x, y, width, height, fill, border);
			return;
		}

		softShadow(graphics, x, y, width, height, radius, 3);

		if (Theme.glassBlur == Theme.GlassBlur.LOW) {
			roundedRect(graphics, x, y, width, height, Math.min(radius, 8), fill);
			// Subtle top sheen — single rect
			graphics.fill(x + 2, y + 2, x + width - 2, y + Math.max(3, height / 5), ARGB.color(14, 255, 255, 255));
			roundedBorder(graphics, x, y, width, height, Math.min(radius, 8), border, 1);
			return;
		}

		roundedRect(graphics, x, y, width, height, radius, ARGB.color(Math.min(255, ARGB.alpha(fill) + 12), ARGB.red(fill), ARGB.green(fill), ARGB.blue(fill)));
		roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(0, radius - 1), fill);
		if (Theme.glassBlur == Theme.GlassBlur.HIGH) {
			graphics.fill(x + 2, y + 2, x + width - 2, y + Math.max(3, height / 4), ARGB.color(16, 255, 255, 255));
		} else {
			graphics.fill(x + 2, y + 2, x + width - 2, y + Math.max(3, height / 5), ARGB.color(12, 255, 255, 255));
		}
		roundedBorder(graphics, x, y, width, height, radius, border, 1);
	}

	public static void enableScissor(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.enableScissor(x, y, x + width, y + height);
	}

	public static void disableScissor(GuiGraphics graphics) {
		graphics.disableScissor();
	}

	public static void borderRect(GuiGraphics graphics, int x, int y, int width, int height, int color) {
		if (width <= 0 || height <= 0) {
			return;
		}
		graphics.fill(x, y, x + width, y + 1, color);
		graphics.fill(x, y + height - 1, x + width, y + height, color);
		graphics.fill(x, y, x + 1, y + height, color);
		graphics.fill(x + width - 1, y, x + width, y + height, color);
	}

	private static void fillCornersSpan(GuiGraphics graphics, int x, int y, int width, int height, int r, int color) {
		int[] inset = CORNER_INSET[r];
		for (int i = 0; i < r; i++) {
			int d = inset[i];
			// top-left
			graphics.fill(x + d, y + i, x + r, y + i + 1, color);
			// top-right
			graphics.fill(x + width - r, y + i, x + width - d, y + i + 1, color);
			// bottom-left
			graphics.fill(x + d, y + height - i - 1, x + r, y + height - i, color);
			// bottom-right
			graphics.fill(x + width - r, y + height - i - 1, x + width - d, y + height - i, color);
		}
	}
}
