package dev.g00d.client.util;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class ColorUtil {
	private ColorUtil() {
	}

	public static int rgba(int r, int g, int b, int a) {
		return ARGB.color(a, r, g, b);
	}

	public static int rgb(int r, int g, int b) {
		return ARGB.color(255, r, g, b);
	}

	public static int withAlpha(int color, int alpha) {
		return ARGB.color(Mth.clamp(alpha, 0, 255), ARGB.red(color), ARGB.green(color), ARGB.blue(color));
	}

	public static int lerp(float t, int from, int to) {
		return ARGB.linearLerp(Mth.clamp(t, 0.0f, 1.0f), from, to);
	}

	public static int multiplyAlpha(int color, float factor) {
		return ARGB.multiplyAlpha(color, Mth.clamp(factor, 0.0f, 1.0f));
	}
}
