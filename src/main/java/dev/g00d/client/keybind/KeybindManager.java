package dev.g00d.client.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.G00DScreen;
import dev.g00d.client.module.Module;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class KeybindManager {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(G00DClient.id("main"));

	private KeyMapping openMenuKey;

	public void register() {
		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
			"key.g00d-client.open_menu",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_RIGHT_SHIFT,
			CATEGORY
		));
	}

	public KeyMapping getOpenMenuKey() {
		return openMenuKey;
	}

	public void onTick(Minecraft client) {
		if (client == null) {
			return;
		}

		while (openMenuKey != null && openMenuKey.consumeClick()) {
			if (client.screen instanceof G00DScreen) {
				client.setScreen(null);
			} else if (client.screen == null) {
				client.setScreen(new G00DScreen());
			}
		}

		if (client.screen != null) {
			return;
		}

		for (Module module : G00DClient.get().modules().getAll()) {
			int key = module.getKeybind().getKey();
			if (key == GLFW.GLFW_KEY_UNKNOWN) {
				continue;
			}
			if (wasPressed(client, key)) {
				module.toggle();
			}
		}
	}

	private boolean wasPressed(Minecraft client, int key) {
		long window = client.getWindow().handle();
		boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
		Boolean previous = pressed.put(key, down);
		return down && (previous == null || !previous);
	}

	private final java.util.Map<Integer, Boolean> pressed = new java.util.HashMap<>();
}
