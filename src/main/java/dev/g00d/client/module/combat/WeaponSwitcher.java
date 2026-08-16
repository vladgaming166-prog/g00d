package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class WeaponSwitcher extends Module {
	private final ModeSetting prefer = addSetting(new ModeSetting("Prefer", "Preferred weapon", "Sword", "Sword", "Axe", "Best"));
	private final BooleanSetting onlyCombat = addSetting(new BooleanSetting("Only Combat", "Only switch when looking at a living entity", true));

	public WeaponSwitcher() {
		super("Weapon Switcher", "Switch hotbar to preferred weapon", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (onlyCombat.get() && !(client.crosshairPickEntity instanceof LivingEntity)) return;
		Inventory inv = client.player.getInventory();
		int best = -1;
		float bestScore = -1;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			float score = score(stack);
			if (score > bestScore) {
				bestScore = score;
				best = i;
			}
		}
		if (best >= 0 && inv.getSelectedSlot() != best && bestScore > 0) {
			inv.setSelectedSlot(best);
		}
	}

	private float score(ItemStack stack) {
		if (stack.isEmpty()) return -1;
		boolean sword = stack.is(ItemTags.SWORDS);
		boolean axe = stack.is(ItemTags.AXES);
		if (prefer.is("Sword")) return sword ? 2 : (axe ? 1 : -1);
		if (prefer.is("Axe")) return axe ? 2 : (sword ? 1 : -1);
		return (sword || axe) ? 2 : -1;
	}
}
