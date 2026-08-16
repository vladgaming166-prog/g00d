package dev.g00d.client.module.movement;

import dev.g00d.client.mixin.LivingEntityAccessor;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

public final class FastUse extends Module {
	private final NumberSetting ticks = addSetting(new NumberSetting("Remaining", "Force remaining use ticks", 1.0, 0.0, 5.0, 1.0));

	public FastUse() {
		super("FastUse", "Finish item use faster", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (client.player.isUsingItem() && client.player.getUseItemRemainingTicks() > ticks.getInt()) {
			((LivingEntityAccessor) client.player).g00d$setUseItemRemaining(ticks.getInt());
		}
	}
}
