package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class BreezilyBridge extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Placement delay ms", 40.0, 0.0, 200.0, 5.0));
	private final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", "Look down while bridging", true));
	private final BridgingController controller = new BridgingController();

	public BreezilyBridge() {
		super("Breezily Bridge", "Breezily-style bridging", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onEnable() {
		controller.style(BridgingController.Style.BREEZILY).resetStats();
	}

	@Override
	public void onTick(Minecraft client) {
		controller.style(BridgingController.Style.BREEZILY).delay(delay.getLong()).rotateDown(rotate.get()).tick(client);
	}
}
