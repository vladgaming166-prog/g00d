package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Knockback extends Module {
	private static volatile boolean active;
	private static volatile double hPercent = 100.0;
	private static volatile double vPercent = 100.0;

	private final BooleanSetting modify = addSetting(new BooleanSetting("Modify", "Modify outgoing/taken knockback scale", true));
	private final NumberSetting horizontal = addSetting(new NumberSetting("Horizontal", "Horizontal percent", 100.0, 0.0, 200.0, 1.0));
	private final NumberSetting vertical = addSetting(new NumberSetting("Vertical", "Vertical percent", 100.0, 0.0, 200.0, 1.0));

	public Knockback() {
		super("Knockback", "Additional knockback scaling controls", Category.COMBAT, UiCategory.PVP_GOD);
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
		active = isEnabled() && modify.get();
		hPercent = horizontal.getValue();
		vPercent = vertical.getValue();
	}
}
