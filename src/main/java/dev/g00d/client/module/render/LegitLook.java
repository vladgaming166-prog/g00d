package dev.g00d.client.module.render;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class LegitLook extends Module {
	private final NumberSetting smoothness = addSetting(new NumberSetting("Smoothness", "Look smoothing factor", 0.4, 0.05, 1.0, 0.05));

	public LegitLook() {
		super("Legit Look", "Smooths abrupt camera snaps", Category.RENDER, UiCategory.PVP_GOD);
	}

	private float lastYaw;
	private float lastPitch;
	private boolean init;

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (!init) {
			lastYaw = client.player.getYRot();
			lastPitch = client.player.getXRot();
			init = true;
			return;
		}
		float s = smoothness.getFloat();
		float yaw = Mth.rotLerp(s, lastYaw, client.player.getYRot());
		float pitch = Mth.lerp(s, lastPitch, client.player.getXRot());
		client.player.setYRot(yaw);
		client.player.setXRot(pitch);
		lastYaw = yaw;
		lastPitch = pitch;
	}

	@Override
	public void onDisable() {
		init = false;
	}
}
