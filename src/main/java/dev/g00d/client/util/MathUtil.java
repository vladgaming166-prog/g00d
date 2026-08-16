package dev.g00d.client.util;

import net.minecraft.util.Mth;

public final class MathUtil {
	private MathUtil() {
	}

	public static double clamp(double value, double min, double max) {
		return Mth.clamp(value, min, max);
	}

	public static float clamp(float value, float min, float max) {
		return Mth.clamp(value, min, max);
	}

	public static int clamp(int value, int min, int max) {
		return Mth.clamp(value, min, max);
	}

	public static double lerp(double delta, double start, double end) {
		return Mth.lerp(delta, start, end);
	}

	public static float lerp(float delta, float start, float end) {
		return Mth.lerp(delta, start, end);
	}

	public static float wrapDegrees(float degrees) {
		return Mth.wrapDegrees(degrees);
	}

	public static double wrapDegrees(double degrees) {
		return Mth.wrapDegrees(degrees);
	}

	public static double snap(double value, double min, double max, double step) {
		double clamped = clamp(value, min, max);
		if (step <= 0.0) {
			return clamped;
		}
		double steps = Math.round((clamped - min) / step);
		return clamp(min + steps * step, min, max);
	}
}
