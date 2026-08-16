package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.g00d.client.util.MathUtil;

public final class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;

	public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
		super(name, description, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step <= 0.0 ? 0.1 : step;
		set(defaultValue);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	public double getValue() {
		return get();
	}

	public float getFloat() {
		return get().floatValue();
	}

	public int getInt() {
		return (int) Math.round(get());
	}

	public long getLong() {
		return Math.round(get());
	}

	@Override
	public void set(Double value) {
		if (value == null) {
			return;
		}
		double snapped = MathUtil.snap(value, min, max, step);
		super.set(snapped);
	}

	public void setValue(double value) {
		set(value);
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsDouble());
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}
}
