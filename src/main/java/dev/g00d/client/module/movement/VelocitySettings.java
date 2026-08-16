package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class VelocitySettings extends Module {
	private static volatile double h = 100.0;
	private static volatile double v = 100.0;
	private static volatile boolean active;

	private final NumberSetting horizontal = addSetting(new NumberSetting("Horizontal", "Horizontal velocity percent", 100.0, 0.0, 100.0, 1.0));
	private final NumberSetting vertical = addSetting(new NumberSetting("Vertical", "Vertical velocity percent", 100.0, 0.0, 100.0, 1.0));
	private final BooleanSetting apply = addSetting(new BooleanSetting("Apply", "Apply velocity scaling", true));

	public VelocitySettings() {
		super("Velocity Settings", "Movement-side velocity preferences", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	public static boolean isActive() { return active; }
	public static double getH() { return h / 100.0; }
	public static double getV() { return v / 100.0; }

	@Override
	public void onDisable() { active = false; }

	@Override
	public void onTick(Minecraft client) {
		active = isEnabled() && apply.get();
		h = horizontal.getValue();
		v = vertical.getValue();
	}
}
