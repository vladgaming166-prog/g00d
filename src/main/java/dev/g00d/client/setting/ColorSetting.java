package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.util.ARGB;

public final class ColorSetting extends Setting<Integer> {
	public ColorSetting(String name, String description, int defaultArgb) {
		super(name, description, defaultArgb);
	}

	public int getArgb() {
		return get();
	}

	public int getRgb() {
		return get() & 0x00FFFFFF;
	}

	public int withAlpha(int alpha) {
		return ARGB.color(alpha, ARGB.red(get()), ARGB.green(get()), ARGB.blue(get()));
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsInt());
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}
}
