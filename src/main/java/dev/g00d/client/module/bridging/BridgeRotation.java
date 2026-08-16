package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class BridgeRotation extends Module {
	private final NumberSetting pitch = addSetting(new NumberSetting("Pitch", "Bridge look pitch", 76.0, 40.0, 90.0, 0.5));
	private final NumberSetting yawSnap = addSetting(new NumberSetting("Yaw Snap", "Snap yaw to N degrees", 45.0, 1.0, 90.0, 1.0));

	public BridgeRotation() {
		super("Bridge Rotation", "Assist bridge pitch/yaw", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		client.player.setXRot(pitch.getFloat());
		float snap = yawSnap.getFloat();
		float yaw = client.player.getYRot();
		float snapped = Math.round(yaw / snap) * snap;
		client.player.setYRot(snapped);
	}
}
