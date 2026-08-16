package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import org.lwjgl.glfw.GLFW;

public final class KeybindSetting extends Setting<Integer> {
	public static final int NONE = GLFW.GLFW_KEY_UNKNOWN;

	public KeybindSetting(String name, String description, int defaultKey) {
		super(name, description, defaultKey);
	}

	public int getKey() {
		return get();
	}

	public boolean isBound() {
		return get() != NONE && get() != GLFW.GLFW_KEY_UNKNOWN;
	}

	public void clear() {
		set(NONE);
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
