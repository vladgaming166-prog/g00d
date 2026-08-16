package dev.g00d.client.hud.elements;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;

public final class PotionHud extends HudElement {
	public PotionHud() {
		super("Potions", 8, 266);
	}

	@Override
	public int getWidth() {
		return 120;
	}

	@Override
	public int getHeight() {
		return 48;
	}

	@Override
	public void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta) {
		if (client.player == null) {
			return;
		}
		Collection<MobEffectInstance> effects = client.player.getActiveEffects();
		int rows = Math.max(1, Math.min(4, effects.size()));
		int height = 14 + rows * 12;
		int x = (int) getX();
		int y = (int) getY();
		GlassRenderer.frostedPanel(graphics, x, y, getWidth(), height, 5, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Effects", x + 8, y + 4, Theme.CYAN, false);
		int cy = y + 16;
		int count = 0;
		for (MobEffectInstance effect : effects) {
			if (count++ >= 4) {
				break;
			}
			String line = effect.getEffect().value().getDisplayName().getString() + " " + (effect.getAmplifier() + 1);
			graphics.drawString(client.font, line, x + 8, cy, Theme.TEXT, false);
			cy += 12;
		}
		if (effects.isEmpty()) {
			graphics.drawString(client.font, "None", x + 8, y + 18, Theme.TEXT_DIM, false);
		}
	}
}
