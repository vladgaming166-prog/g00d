package dev.g00d.client.module;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ModuleManager {
	private final Map<String, Module> modules = new LinkedHashMap<>();

	public void register(Module module) {
		modules.put(module.getName().toLowerCase(Locale.ROOT), module);
	}

	/**
	 * Placeholder for module registration. Another agent will populate this.
	 */
	public void registerDefaults() {
		// Modules are registered by a follow-up agent.
	}

	public Optional<Module> get(String name) {
		if (name == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(modules.get(name.toLowerCase(Locale.ROOT)));
	}

	public Module getByName(String name) {
		return get(name).orElse(null);
	}

	public List<Module> getAll() {
		return Collections.unmodifiableList(new ArrayList<>(modules.values()));
	}

	public List<Module> getByCategory(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getByUiCategory(UiCategory uiCategory) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.getUiCategory() == uiCategory) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getEnabled() {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.isEnabled()) {
				result.add(module);
			}
		}
		return result;
	}

	public void toggle(String name) {
		get(name).ifPresent(Module::toggle);
	}

	public void onTick(Minecraft client) {
		for (Module module : modules.values()) {
			if (module.isEnabled()) {
				module.onTick(client);
			}
		}
	}
}
