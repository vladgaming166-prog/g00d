package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class SprintControl extends Module {
	private final BooleanSetting force = addSetting(new BooleanSetting("Force Sprint", "Force sprint while bridging", true));
	private final BooleanSetting cancelOnSneak = addSetting(new BooleanSetting("Cancel On Sneak", "Stop sprint when sneaking", true));

	public SprintControl() {
		super("Sprint Control", "Control sprint during bridges", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (cancelOnSneak.get() && client.player.isShiftKeyDown()) {
			client.player.setSprinting(false);
			return;
		}
		if (force.get() && client.player.input.hasForwardImpulse()) {
			client.player.setSprinting(true);
		}
	}
}
