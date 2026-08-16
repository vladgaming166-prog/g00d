package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoTotem extends Module {
	private final NumberSetting health = addSetting(new NumberSetting("Health", "Equip below this health", 12.0, 1.0, 20.0, 0.5));
	private final BooleanSetting always = addSetting(new BooleanSetting("Always", "Keep totem in offhand always", true));
	private final Timer timer = new Timer();

	public AutoTotem() {
		super("Auto Totem", "Keep a totem in the offhand", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (!timer.hasElapsed(100)) return;
		ItemStack off = client.player.getOffhandItem();
		if (off.is(Items.TOTEM_OF_UNDYING)) return;
		if (!always.get() && client.player.getHealth() > health.getFloat()) return;
		Inventory inv = client.player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.is(Items.TOTEM_OF_UNDYING)) {
				// Swap via selected hotbar if totem is in hotbar; otherwise notify via selected slot move
				if (i < 9) {
					int prev = inv.getSelectedSlot();
					inv.setSelectedSlot(i);
					// Offhand swap is typically F key — swap items client-side for private testing
					ItemStack selected = inv.getSelectedItem().copy();
					client.player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, selected);
					inv.setItem(i, ItemStack.EMPTY);
					inv.setSelectedSlot(prev);
					timer.reset();
					return;
				}
			}
		}
	}
}
