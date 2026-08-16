package dev.g00d.client.module.render;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class DamageIndicators extends Module {
	private final BooleanSetting show = addSetting(new BooleanSetting("Show", "Show floating damage text", true));
	private final List<Entry> entries = new ArrayList<>();
	private float lastHealth = -1;

	private record Entry(String text, long born, int x, int y) {}

	public DamageIndicators() {
		super("Damage Indicators", "Show damage dealt/taken indicators", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		float hp = client.player.getHealth();
		if (lastHealth > 0 && hp < lastHealth) {
			float dmg = lastHealth - hp;
			entries.add(new Entry(String.format("-%.1f", dmg), System.currentTimeMillis(),
				client.getWindow().getGuiScaledWidth() / 2 + 20, client.getWindow().getGuiScaledHeight() / 2 - 10));
		}
		if (client.crosshairPickEntity instanceof LivingEntity living && living.hurtTime == living.hurtDuration - 1) {
			entries.add(new Entry("Hit", System.currentTimeMillis(),
				client.getWindow().getGuiScaledWidth() / 2 - 10, client.getWindow().getGuiScaledHeight() / 2 - 30));
		}
		lastHealth = hp;
		entries.removeIf(e -> System.currentTimeMillis() - e.born > 1000);
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		if (!show.get()) return;
		Minecraft client = Minecraft.getInstance();
		for (Entry e : entries) {
			long age = System.currentTimeMillis() - e.born;
			graphics.drawString(client.font, e.text, e.x, e.y - (int) (age / 50), 0xFF5555, true);
		}
	}
}
