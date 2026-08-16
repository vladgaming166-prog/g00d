package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class BridgeAssist extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Place delay", 45.0, 0.0, 200.0, 5.0));
	private final BooleanSetting edgeSneak = addSetting(new BooleanSetting("Edge Sneak", "Sneak on edges", true));
	private final BridgingController controller = new BridgingController();

	public BridgeAssist() {
		super("Bridge Assist", "General bridging assistance", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		controller.style(BridgingController.Style.NORMAL).delay(delay.getLong()).sneakOnEdge(edgeSneak.get()).autoPlace(true).tick(client);
	}
}
