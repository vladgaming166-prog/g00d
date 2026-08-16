package dev.g00d.client.module;

import dev.g00d.client.G00DClient;
import dev.g00d.client.setting.KeybindSetting;
import dev.g00d.client.setting.Setting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
	private final String name;
	private final String description;
	private final Category category;
	private final UiCategory uiCategory;
	private final List<Setting<?>> settings = new ArrayList<>();
	private final KeybindSetting keybind;
	private boolean enabled;
	private boolean rendersHud;

	protected Module(String name, String description, Category category, UiCategory uiCategory) {
		this(name, description, category, uiCategory, GLFW.GLFW_KEY_UNKNOWN);
	}

	protected Module(String name, String description, Category category, UiCategory uiCategory, int defaultKey) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.uiCategory = uiCategory;
		this.keybind = addSetting(new KeybindSetting("Keybind", "Toggle key for " + name, defaultKey));
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public UiCategory getUiCategory() {
		return uiCategory;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public KeybindSetting getKeybind() {
		return keybind;
	}

	public List<Setting<?>> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	protected <T extends Setting<?>> T addSetting(T setting) {
		settings.add(setting);
		return setting;
	}

	public void setEnabled(boolean enabled) {
		setEnabled(enabled, true);
	}

	public void setEnabled(boolean enabled, boolean notify) {
		if (this.enabled == enabled) {
			return;
		}
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
		onToggle();
		if (notify && G00DClient.get() != null && G00DClient.get().notifications() != null) {
			G00DClient.get().notifications().push(
				name + (enabled ? " enabled" : " disabled"),
				enabled ? dev.g00d.client.notify.NotificationManager.Type.SUCCESS
					: dev.g00d.client.notify.NotificationManager.Type.INFO
			);
		}
	}

	public void toggle() {
		setEnabled(!enabled, true);
	}

	public void onEnable() {
	}

	public void onDisable() {
	}

	public void onToggle() {
	}

	public void onTick(Minecraft client) {
	}

	/** Modules that draw overlays must call {@link #enableHudRender()} in their constructor. */
	protected void enableHudRender() {
		this.rendersHud = true;
	}

	public boolean rendersHud() {
		return rendersHud;
	}

	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
	}
}
