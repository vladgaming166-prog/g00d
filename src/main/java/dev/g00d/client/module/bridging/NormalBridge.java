package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class NormalBridge extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Placement Delay", "ms between placements", 55.0, 0.0, 200.0, 5.0));
	private final NumberSetting pitch = addSetting(new NumberSetting("Pitch", "Look-down pitch", 75.0, 60.0, 90.0, 1.0));
	private final NumberSetting rotSpeed = addSetting(new NumberSetting("Rotation Speed", "Pitch lerp factor", 0.45, 0.05, 1.0, 0.05));
	private final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", "Smooth look down", true));
	private final BooleanSetting sneakEdge = addSetting(new BooleanSetting("Sneak on Edge", "Hold sneak near edges", true));
	private final BooleanSetting sprint = addSetting(new BooleanSetting("Sprint", "Keep sprint while bridging", false));
	private final BooleanSetting safety = addSetting(new BooleanSetting("Safety", "Emergency sneak on fall", true));
	private final BridgeEngine engine = new BridgeEngine();

	public NormalBridge() {
		super("Normal Bridge", "Deterministic standard bridging assist", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onEnable() {
		engine.mode(BridgeEngine.Mode.NORMAL).resetStats();
	}

	@Override
	public void onTick(Minecraft client) {
		engine.mode(BridgeEngine.Mode.NORMAL)
			.delay(delay.getLong())
			.pitch(pitch.getFloat())
			.rotationSpeed(rotSpeed.getFloat())
			.rotate(rotate.get())
			.sneakOnEdge(sneakEdge.get())
			.sprint(sprint.get())
			.safety(safety.get())
			.tick(client);
	}
}
