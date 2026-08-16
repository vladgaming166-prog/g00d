package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class AutoBlockSelection extends Module {
	public AutoBlockSelection() {
		super("Auto Block Selection", "Auto-select largest block stack", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		Inventory inv = client.player.getInventory();
		int best = -1;
		int bestCount = 0;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.getItem() instanceof BlockItem && stack.getCount() > bestCount) {
				bestCount = stack.getCount();
				best = i;
			}
		}
		if (best >= 0) inv.setSelectedSlot(best);
	}
}
