package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class BlockSelection extends Module {
	private final BooleanSetting preferSolid = addSetting(new BooleanSetting("Prefer Solid", "Prefer solid block items", true));

	public BlockSelection() {
		super("Block Selection", "Prefer block items in hotbar", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		Inventory inv = client.player.getInventory();
		if (inv.getSelectedItem().getItem() instanceof BlockItem) return;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.getItem() instanceof BlockItem) {
				inv.setSelectedSlot(i);
				return;
			}
		}
	}
}
