package dev.g00d.client.module.movement;

import dev.g00d.client.mixin.LivingEntityAccessor;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public final class FastEat extends Module {
	private final NumberSetting finishAt = addSetting(new NumberSetting("Finish At", "Remaining ticks to finish food", 1.0, 0.0, 10.0, 1.0));

	public FastEat() {
		super("FastEat", "Eat food faster", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		ItemStack using = client.player.getUseItem();
		if (!client.player.isUsingItem() || using.isEmpty()) return;
		if (!using.has(DataComponents.FOOD)) return;
		if (client.player.getUseItemRemainingTicks() > finishAt.getInt()) {
			((LivingEntityAccessor) client.player).g00d$setUseItemRemaining(finishAt.getInt());
		}
	}
}
