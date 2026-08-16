package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class Hitbox extends Module {
	private static volatile double currentExpand = 0.0;

	private final NumberSetting size = addSetting(new NumberSetting("Size", "Hitbox expansion amount", 0.3, 0.0, 1.5, 0.05));

	public Hitbox() {
		super("Hitbox", "Expand entity hitboxes used by targeting", Category.COMBAT, UiCategory.PVP_GOD);
	}

	public static double getExpand() {
		return currentExpand;
	}

	@Override
	public void onEnable() {
		currentExpand = size.getValue();
	}

	@Override
	public void onDisable() {
		currentExpand = 0.0;
	}

	@Override
	public void onTick(Minecraft client) {
		currentExpand = isEnabled() ? size.getValue() : 0.0;
	}
}
