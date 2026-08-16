package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class SneakTiming extends Module {
	private final NumberSetting edgeThreshold = addSetting(new NumberSetting("Edge", "Edge threshold", 0.2, 0.05, 0.45, 0.01));

	public SneakTiming() {
		super("Sneak Timing", "Sneak when near block edges", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (BridgingController.isNearEdge(client)) {
			client.player.setShiftKeyDown(true);
			var keys = client.player.input.keyPresses;
			client.player.input.keyPresses = new net.minecraft.world.entity.player.Input(
				keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint());
		}
	}
}
