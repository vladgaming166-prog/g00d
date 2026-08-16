package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class Sprint extends Module {
	private final BooleanSetting omni = addSetting(new BooleanSetting("Omni", "Sprint in any direction", false));

	public Sprint() {
		super("Sprint", "Keep sprinting while moving", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		boolean moving = client.player.input.hasForwardImpulse() || (omni.get() && client.player.input.getMoveVector().lengthSquared() > 1.0E-5F);
		if (moving && !client.player.isSprinting() && !client.player.isUsingItem()) {
			client.player.setSprinting(true);
		}
	}
}
