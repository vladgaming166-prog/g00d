package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class JumpTiming extends Module {
	private final BooleanSetting telly = addSetting(new BooleanSetting("Telly Jump", "Jump when moving forward on ground", false));

	public JumpTiming() {
		super("Jump Timing", "Assist jump timing for telly bridges", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (telly.get() && client.player.onGround() && client.player.input.hasForwardImpulse() && !client.player.isShiftKeyDown()) {
			client.player.jumpFromGround();
		}
	}
}
