package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BooleanSetting extends Setting<Boolean> {
	public BooleanSetting(String name, String description, boolean defaultValue) {
		super(name, description, defaultValue);
	}

	public boolean getValue() {
		return get();
	}

	public void toggle() {
		set(!get());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsBoolean());
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}
}
