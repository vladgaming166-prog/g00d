package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHud extends HudElement {
	public ArmorHud() {
		super("Armor", 8, 236);
	}

	@Override
	public int getWidth() {
		return 84;
	}

	@Override
	public int getHeight() {
		return 22;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		if (client.player == null) {
			return;
		}
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), getHeight(), 5, Theme.PANEL_BG, Theme.BORDER);
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		int ix = x + 4;
		for (EquipmentSlot slot : slots) {
			ItemStack stack = client.player.getItemBySlot(slot);
			graphics.renderItem(stack, ix, y + 3);
			ix += 20;
		}
	}
}
