package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Velocity extends Module {
	private static volatile boolean active;
	private static volatile double hPercent = 100.0;
	private static volatile double vPercent = 100.0;

	private final BooleanSetting enabledScale = addSetting(new BooleanSetting("Scale Knockback", "Scale received knockback", true));
	private final NumberSetting horizontal = addSetting(new NumberSetting("Horizontal", "Horizontal knockback percent", 0.0, 0.0, 100.0, 1.0));
	private final NumberSetting vertical = addSetting(new NumberSetting("Vertical", "Vertical knockback percent", 0.0, 0.0, 100.0, 1.0));
	private final BooleanSetting onlyPlayers = addSetting(new BooleanSetting("Combat Only", "Only while recently hurt", true));

	public Velocity() {
		super("Velocity", "Scale knockback taken from hits", Category.COMBAT, UiCategory.PVP_GOD);
	}

	public static boolean isActive() {
		return active;
	}

	public static double getHorizontalFactor() {
		return hPercent / 100.0;
	}

	public static double getVerticalFactor() {
		return vPercent / 100.0;
	}

	@Override
	public void onEnable() {
		sync();
	}

	@Override
	public void onDisable() {
		active = false;
	}

	@Override
	public void onTick(Minecraft client) {
		sync();
	}

	private void sync() {
		active = isEnabled() && enabledScale.get();
		hPercent = horizontal.getValue();
		vPercent = vertical.getValue();
	}
}
