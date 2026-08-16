package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.Minecraft;

public final class AutoSprint extends Module {
	public AutoSprint() {
		super("AutoSprint", "Automatically sprint when moving forward", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (client.player.input.hasForwardImpulse() && !client.player.horizontalCollision) {
			client.player.setSprinting(true);
		}
	}
}
