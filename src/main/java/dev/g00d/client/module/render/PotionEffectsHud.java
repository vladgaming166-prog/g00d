package dev.g00d.client.module.render;

import dev.g00d.client.G00DClient;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.Minecraft;

public final class PotionEffectsHud extends Module {
	public PotionEffectsHud() {
		super("Potion Effects HUD", "Toggle potion effects HUD", Category.RENDER, UiCategory.PVP_GOD);
	}

	@Override
	public void onEnable() {
		setHudVisible(true);
	}

	@Override
	public void onDisable() {
		setHudVisible(false);
	}

	@Override
	public void onTick(Minecraft client) {
		setHudVisible(isEnabled());
	}

	private void setHudVisible(boolean visible) {
		if (G00DClient.get() == null || G00DClient.get().hud() == null) return;
		HudElement element = G00DClient.get().hud().findByName("Potions");
		if (element != null) element.setVisible(visible);
	}
}
