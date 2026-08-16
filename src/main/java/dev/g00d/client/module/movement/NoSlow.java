package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;

public final class NoSlow extends Module {
	private final BooleanSetting items = addSetting(new BooleanSetting("Items", "Cancel item-use slowdown", true));

	public NoSlow() {
		super("NoSlow", "Reduce slowdown while using items", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		// Hooked by LocalPlayerMixin looking up module name "NoSlow".
	}
}
