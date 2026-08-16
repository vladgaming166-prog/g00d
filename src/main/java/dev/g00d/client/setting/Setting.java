package dev.g00d.client.setting;

import java.util.function.Supplier;

public abstract class Setting<T> {
	private final String name;
	private final String description;
	private T value;
	private final T defaultValue;
	private Supplier<Boolean> visibility = () -> true;

	protected Setting(String name, String description, T defaultValue) {
		this.name = name;
		this.description = description;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public T getDefault() {
		return defaultValue;
	}

	public void reset() {
		this.value = defaultValue;
	}

	public boolean isVisible() {
		return visibility.get();
	}

	public Setting<T> visibleWhen(Supplier<Boolean> visibility) {
		this.visibility = visibility;
		return this;
	}

	public abstract void fromJson(com.google.gson.JsonElement element);

	public abstract com.google.gson.JsonElement toJson();
}
