package dev.g00d.client;

import dev.g00d.client.config.ConfigManager;
import dev.g00d.client.event.EventBus;
import dev.g00d.client.friend.FriendManager;
import dev.g00d.client.hud.HudManager;
import dev.g00d.client.keybind.KeybindManager;
import dev.g00d.client.module.ModuleManager;
import dev.g00d.client.notify.NotificationManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class G00DClient implements ClientModInitializer {
	public static final String MOD_ID = "g00d-client";
	public static final String NAME = "G00D Client";
	public static final String VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	private static G00DClient INSTANCE;

	private final EventBus eventBus = new EventBus();
	private ModuleManager moduleManager;
	private ConfigManager configManager;
	private KeybindManager keybindManager;
	private HudManager hudManager;
	private NotificationManager notificationManager;
	private FriendManager friendManager;

	@Override
	public void onInitializeClient() {
		INSTANCE = this;
		LOGGER.info("Loading {} v{}", NAME, VERSION);

		friendManager = new FriendManager();
		notificationManager = new NotificationManager();
		moduleManager = new ModuleManager();
		moduleManager.registerDefaults();
		configManager = new ConfigManager();
		keybindManager = new KeybindManager();
		hudManager = new HudManager();

		keybindManager.register();
		hudManager.register();
		configManager.load();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			keybindManager.onTick(client);
			dev.g00d.client.target.TargetManager.get().tick(client);
			moduleManager.onTick(client);
			notificationManager.onTick();
			hudManager.onTick(client);
		});

		HudElementRegistry.attachElementBefore(
			VanillaHudElements.CHAT,
			id("hud"),
			(graphics, delta) -> {
				hudManager.render(graphics, delta);
				notificationManager.render(graphics);
			}
		);

		notificationManager.push(NAME + " loaded", NotificationManager.Type.SUCCESS);
		LOGGER.info("{} ready — press Right Shift in-game", NAME);
	}

	public static G00DClient get() {
		return INSTANCE;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public EventBus events() {
		return eventBus;
	}

	public ModuleManager modules() {
		return moduleManager;
	}

	public ConfigManager config() {
		return configManager;
	}

	public KeybindManager keybinds() {
		return keybindManager;
	}

	public HudManager hud() {
		return hudManager;
	}

	public NotificationManager notifications() {
		return notificationManager;
	}

	public FriendManager friends() {
		return friendManager;
	}
}
