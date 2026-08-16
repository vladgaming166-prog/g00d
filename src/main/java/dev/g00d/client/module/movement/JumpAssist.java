package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class JumpAssist extends Module {
	private final BooleanSetting autoJump = addSetting(new BooleanSetting("Auto Jump", "Jump when colliding horizontally while moving", true));

	public JumpAssist() {
		super("Jump Assist", "Help with timing jumps", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (autoJump.get() && client.player.onGround() && client.player.horizontalCollision && client.player.input.hasForwardImpulse()) {
			client.player.jumpFromGround();
		}
	}
}
