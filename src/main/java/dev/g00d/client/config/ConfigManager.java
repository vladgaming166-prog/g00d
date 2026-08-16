package dev.g00d.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.module.Module;
import dev.g00d.client.notify.NotificationManager;
import dev.g00d.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path configDir;
	private final Path configFile;

	private float guiScale = 1.0f;
	private float guiX = -1.0f;
	private float guiY = -1.0f;

	public ConfigManager() {
		this.configDir = FabricLoader.getInstance().getConfigDir().resolve("g00d-client");
		this.configFile = configDir.resolve("config.json");
	}

	public Path getConfigDir() {
		return configDir;
	}

	public Path getConfigFile() {
		return configFile;
	}

	public float getGuiScale() {
		return guiScale;
	}

	public void setGuiScale(float guiScale) {
		this.guiScale = Math.max(0.75f, Math.min(1.5f, guiScale));
		Theme.guiScale = this.guiScale;
	}

	public float getGuiX() {
		return guiX;
	}

	public float getGuiY() {
		return guiY;
	}

	public void setGuiPos(float x, float y) {
		this.guiX = x;
		this.guiY = y;
	}

	public void load() {
		try {
			Files.createDirectories(configDir);
			if (!Files.exists(configFile)) {
				save();
				return;
			}
			try (Reader reader = Files.newBufferedReader(configFile)) {
				JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
				loadModules(root.getAsJsonObject("modules"));
				loadHud(root.getAsJsonObject("hud"));
				loadGui(root.getAsJsonObject("gui"));
				loadTheme(root.getAsJsonObject("theme"));
			}
			G00DClient.LOGGER.info("Loaded config from {}", configFile);
		} catch (Exception e) {
			G00DClient.LOGGER.error("Failed to load config", e);
			if (G00DClient.get() != null && G00DClient.get().notifications() != null) {
				G00DClient.get().notifications().push("Config load failed", NotificationManager.Type.ERROR);
			}
		}
	}

	public void save() {
		saveInternal(true);
	}

	/** Persist without toast spam (e.g. on GUI close). */
	public void saveQuiet() {
		saveInternal(false);
	}

	private void saveInternal(boolean notify) {
		try {
			Files.createDirectories(configDir);
			JsonObject root = new JsonObject();
			root.add("modules", saveModules());
			root.add("hud", saveHud());
			root.add("gui", saveGui());
			root.add("theme", saveTheme());
			try (Writer writer = Files.newBufferedWriter(configFile)) {
				GSON.toJson(root, writer);
			}
			if (notify) {
				G00DClient.LOGGER.info("Saved config to {}", configFile);
				if (G00DClient.get() != null && G00DClient.get().notifications() != null) {
					G00DClient.get().notifications().push("Config saved", NotificationManager.Type.SUCCESS);
				}
			}
		} catch (IOException e) {
			G00DClient.LOGGER.error("Failed to save config", e);
			if (notify && G00DClient.get() != null && G00DClient.get().notifications() != null) {
				G00DClient.get().notifications().push("Config save failed", NotificationManager.Type.ERROR);
			}
		}
	}

	public void reset() {
		for (Module module : G00DClient.get().modules().getAll()) {
			module.setEnabled(false, false);
			for (Setting<?> setting : module.getSettings()) {
				setting.reset();
			}
		}
		for (HudElement element : G00DClient.get().hud().getElements()) {
			element.resetPosition();
			element.setScale(1.0f);
			element.setOpacity(1.0f);
			boolean defOn = element.getName().equals("FPS") || element.getName().equals("Keystrokes");
			element.setVisible(defOn);
		}
		setGuiScale(1.0f);
		setGuiPos(-1.0f, -1.0f);
		Theme.reset();
		save();
		if (G00DClient.get() != null && G00DClient.get().notifications() != null) {
			G00DClient.get().notifications().push("Config reset", NotificationManager.Type.WARNING);
		}
	}

	private void loadModules(JsonObject modulesJson) {
		if (modulesJson == null) {
			return;
		}
		for (Module module : G00DClient.get().modules().getAll()) {
			JsonObject moduleJson = modulesJson.getAsJsonObject(module.getName());
			if (moduleJson == null) {
				continue;
			}
			if (moduleJson.has("enabled")) {
				module.setEnabled(moduleJson.get("enabled").getAsBoolean(), false);
			}
			JsonObject settingsJson = moduleJson.getAsJsonObject("settings");
			if (settingsJson == null) {
				continue;
			}
			for (Setting<?> setting : module.getSettings()) {
				JsonElement element = settingsJson.get(setting.getName());
				if (element != null) {
					setting.fromJson(element);
				}
			}
		}
	}

	private JsonObject saveModules() {
		JsonObject modulesJson = new JsonObject();
		for (Module module : G00DClient.get().modules().getAll()) {
			JsonObject moduleJson = new JsonObject();
			moduleJson.addProperty("enabled", module.isEnabled());
			JsonObject settingsJson = new JsonObject();
			for (Setting<?> setting : module.getSettings()) {
				settingsJson.add(setting.getName(), setting.toJson());
			}
			moduleJson.add("settings", settingsJson);
			modulesJson.add(module.getName(), moduleJson);
		}
		return modulesJson;
	}

	private void loadHud(JsonObject hudJson) {
		if (hudJson == null || G00DClient.get().hud() == null) {
			return;
		}
		for (HudElement element : G00DClient.get().hud().getElements()) {
			JsonObject elementJson = hudJson.getAsJsonObject(element.getName());
			if (elementJson == null) {
				continue;
			}
			if (elementJson.has("x")) {
				element.setX(elementJson.get("x").getAsFloat());
			}
			if (elementJson.has("y")) {
				element.setY(elementJson.get("y").getAsFloat());
			}
			if (elementJson.has("scale")) {
				element.setScale(elementJson.get("scale").getAsFloat());
			}
			if (elementJson.has("visible")) {
				element.setVisible(elementJson.get("visible").getAsBoolean());
			}
			if (elementJson.has("opacity")) {
				element.setOpacity(elementJson.get("opacity").getAsFloat());
			}
		}
	}

	private JsonObject saveHud() {
		JsonObject hudJson = new JsonObject();
		if (G00DClient.get().hud() == null) {
			return hudJson;
		}
		for (HudElement element : G00DClient.get().hud().getElements()) {
			JsonObject elementJson = new JsonObject();
			elementJson.addProperty("x", element.getX());
			elementJson.addProperty("y", element.getY());
			elementJson.addProperty("scale", element.getScale());
			elementJson.addProperty("visible", element.isVisible());
			elementJson.addProperty("opacity", element.getOpacity());
			hudJson.add(element.getName(), elementJson);
		}
		return hudJson;
	}

	private void loadGui(JsonObject guiJson) {
		if (guiJson == null) {
			return;
		}
		if (guiJson.has("scale")) {
			setGuiScale(guiJson.get("scale").getAsFloat());
		}
		if (guiJson.has("x")) {
			guiX = guiJson.get("x").getAsFloat();
		}
		if (guiJson.has("y")) {
			guiY = guiJson.get("y").getAsFloat();
		}
	}

	private JsonObject saveGui() {
		JsonObject guiJson = new JsonObject();
		guiJson.addProperty("scale", guiScale);
		guiJson.addProperty("x", guiX);
		guiJson.addProperty("y", guiY);
		return guiJson;
	}

	private void loadTheme(JsonObject themeJson) {
		if (themeJson == null) {
			return;
		}
		Theme.load(themeJson);
	}

	private JsonObject saveTheme() {
		return Theme.save();
	}
}
