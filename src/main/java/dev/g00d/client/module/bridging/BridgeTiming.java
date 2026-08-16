package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;

public final class BridgeTiming extends Module {
	private final NumberSetting interval = addSetting(new NumberSetting("Interval", "Place cadence ms", 50.0, 10.0, 300.0, 5.0));
	private final Timer timer = new Timer();
	private final BridgingController controller = new BridgingController();

	public BridgeTiming() {
		super("Bridge Timing", "Cadence-controlled placements", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (!timer.hasElapsed(interval.getLong())) return;
		controller.style(BridgingController.Style.NORMAL).delay(0).tick(client);
		timer.reset();
	}
}
