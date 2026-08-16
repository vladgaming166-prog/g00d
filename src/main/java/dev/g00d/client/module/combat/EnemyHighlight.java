package dev.g00d.client.module.combat;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ColorSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class EnemyHighlight extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Highlight range", 64.0, 8.0, 128.0, 1.0));
	private final ColorSetting color = addSetting(new ColorSetting("Color", "Enemy color", ARGB.color(255, 255, 80, 80)));
	private final BooleanSetting ignoreFriends = addSetting(new BooleanSetting("Ignore Friends", "Skip friends", true));
	private final TargetSelector selector = new TargetSelector();
	private LivingEntity focus;

	public EnemyHighlight() {
		super("Enemy Highlight", "Mark nearby enemies on HUD", Category.COMBAT, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		selector.range(range.getValue()).fov(360).players(true).mobs(true).animals(false).friends(!ignoreFriends.get());
		focus = selector.findTarget(client.player, client.level).orElse(null);
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.level == null) return;
		int y = 120;
		int count = 0;
		for (Player player : client.level.players()) {
			if (player == client.player) continue;
			if (ignoreFriends.get() && G00DClient.get() != null && G00DClient.get().friends().isFriend(player)) continue;
			if (client.player.distanceTo(player) > range.getValue()) continue;
			if (count == 0) {
				GlassRenderer.hudPanel(graphics, 8, y, 140, 60, Theme.PANEL_BG, Theme.BORDER);
				graphics.drawString(client.font, "Enemies", 14, y + 4, color.getArgb(), false);
			}
			graphics.drawString(client.font, player.getGameProfile().name(), 14, y + 18 + count * 12, Theme.TEXT, false);
			count++;
			if (count >= 3) break;
		}
		if (focus != null) {
			graphics.drawString(client.font, "Focus: " + focus.getName().getString(), 14, y + 54, Theme.CYAN, false);
		}
	}
}
