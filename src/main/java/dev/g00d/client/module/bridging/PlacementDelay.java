package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class PlacementDelay extends Module {
	private static volatile long delayMs = 50;

	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Shared placement delay ms", 50.0, 0.0, 250.0, 5.0));

	public PlacementDelay() {
		super("Placement Delay", "Shared delay used by bridging helpers", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	public static long getDelayMs() {
		return delayMs;
	}

	@Override
	public void onTick(Minecraft client) {
		delayMs = delay.getLong();
	}
}
