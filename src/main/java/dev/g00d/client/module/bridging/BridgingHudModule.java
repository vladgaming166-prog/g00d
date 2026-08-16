package dev.g00d.client.module.bridging;

import dev.g00d.client.G00DClient;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.Minecraft;

public final class BridgingHudModule extends Module {
	public BridgingHudModule() {
		super("Bridging HUD", "Toggle bridging HUD element", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onEnable() { setVisible(true); }

	@Override
	public void onDisable() { setVisible(false); }

	@Override
	public void onTick(Minecraft client) { setVisible(isEnabled()); }

	private void setVisible(boolean visible) {
		if (G00DClient.get() == null || G00DClient.get().hud() == null) return;
		HudElement el = G00DClient.get().hud().findByName("Bridging");
		if (el != null) el.setVisible(visible);
	}
}
