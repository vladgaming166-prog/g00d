package dev.g00d.client.module.render;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.target.TargetSelector;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;

public final class HealthBars extends Module {
	private final BooleanSetting targetOnly = addSetting(new BooleanSetting("Target Only", "Only show focused target bar", true));
	private final TargetSelector selector = new TargetSelector();

	public HealthBars() {
		super("Health Bars", "Draw health bars for targets", Category.RENDER, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) return;
		selector.range(8).fov(90).players(true).mobs(true).animals(false).friends(false);
		LivingEntity target = selector.findTarget(client.player, client.level).orElse(null);
		if (target == null) return;
		int w = 100;
		int x = client.getWindow().getGuiScaledWidth() / 2 - w / 2;
		int y = client.getWindow().getGuiScaledHeight() / 2 + 20;
		float pct = MthClamp(target.getHealth() / target.getMaxHealth());
		GlassRenderer.roundedRect(graphics, x, y, w, 6, 2, ARGB.color(180, 30, 30, 30));
		GlassRenderer.roundedRect(graphics, x, y, (int) (w * pct), 6, 2, ARGB.color(220, 80, 220, 100));
		graphics.drawString(client.font, target.getName().getString(), x, y - 10, 0xFFFFFF, true);
	}

	private static float MthClamp(float v) {
		return Math.max(0f, Math.min(1f, v));
	}
}
