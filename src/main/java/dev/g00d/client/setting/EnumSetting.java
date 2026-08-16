package dev.g00d.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class EnumSetting<E extends Enum<E>> extends Setting<E> {
	private final Class<E> type;

	public EnumSetting(String name, String description, E defaultValue) {
		super(name, description, defaultValue);
		this.type = defaultValue.getDeclaringClass();
	}

	public Class<E> getType() {
		return type;
	}

	public E[] getValues() {
		return type.getEnumConstants();
	}

	public void cycle(boolean forward) {
		E[] values = getValues();
		int index = get().ordinal();
		index = forward ? (index + 1) % values.length : (index - 1 + values.length) % values.length;
		set(values[index]);
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element == null || !element.isJsonPrimitive()) {
			return;
		}
		String raw = element.getAsString();
		for (E value : getValues()) {
			if (value.name().equalsIgnoreCase(raw)) {
				set(value);
				return;
			}
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name());
	}
}
