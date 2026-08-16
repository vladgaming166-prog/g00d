package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ModeSetting extends Setting<String> {
	private final List<String> modes;

	public ModeSetting(String name, String description, String defaultMode, String... modes) {
		super(name, description, defaultMode);
		this.modes = new ArrayList<>(Arrays.asList(modes));
		if (!this.modes.contains(defaultMode)) {
			this.modes.add(0, defaultMode);
		}
		set(defaultMode);
	}

	public List<String> getModes() {
		return Collections.unmodifiableList(modes);
	}

	public void cycle(boolean forward) {
		int index = modes.indexOf(get());
		if (index < 0) {
			index = 0;
		}
		index = forward ? (index + 1) % modes.size() : (index - 1 + modes.size()) % modes.size();
		set(modes.get(index));
	}

	public boolean is(String mode) {
		return get().equalsIgnoreCase(mode);
	}

	@Override
	public void set(String value) {
		if (value == null) {
			return;
		}
		for (String mode : modes) {
			if (mode.equalsIgnoreCase(value)) {
				super.set(mode);
				return;
			}
		}
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive()) {
			set(element.getAsString());
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}
}
