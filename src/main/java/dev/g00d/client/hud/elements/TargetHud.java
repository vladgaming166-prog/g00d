package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import dev.g00d.client.target.TargetSelector;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public final class TargetHud extends HudElement {
	private final TargetSelector selector = new TargetSelector().range(8).fov(120).players(true).mobs(true);

	public TargetHud() {
		super("Target", 8, 190);
	}

	@Override
	public int getWidth() {
		return 120;
	}

	@Override
	public int getHeight() {
		return 36;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		if (client.player == null || client.level == null) {
			return;
		}
		LivingEntity target = selector.findTarget(client.player, client.level).orElse(null);
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), getHeight(), 6, Theme.PANEL_BG, Theme.BORDER);
		if (target == null) {
			graphics.drawString(client.font, "No target", x + 10, y + 14, Theme.TEXT_DIM, false);
			return;
		}
		String name = target.getName().getString();
		graphics.drawString(client.font, name, x + 8, y + 6, Theme.WHITE, false);
		float ratio = Mth.clamp(target.getHealth() / Math.max(1.0f, target.getMaxHealth()), 0.0f, 1.0f);
		int barW = getWidth() - 16;
		GlassRenderer.roundedRect(graphics, x + 8, y + 22, barW, 6, 3, ColorUtil.withAlpha(Theme.NAVY, 200));
		GlassRenderer.roundedRect(graphics, x + 8, y + 22, Math.max(2, (int) (barW * ratio)), 6, 3, ColorUtil.withAlpha(Theme.CYAN, 230));
	}
}
