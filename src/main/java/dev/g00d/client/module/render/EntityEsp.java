package dev.g00d.client.module.render;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;

public final class EntityEsp extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Entity range", 32.0, 8.0, 64.0, 1.0));
	private int cachedCount;
	private long lastScanMs;
	private String cachedText = "Hostiles: 0";

	public EntityEsp() {
		super("Entity ESP", "Show nearby hostile entities", Category.RENDER, UiCategory.PVP_GOD);
		enableHudRender();
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		long now = System.currentTimeMillis();
		if (now - lastScanMs < 200) return;
		lastScanMs = now;
		AABB box = client.player.getBoundingBox().inflate(range.getValue());
		int count = 0;
		for (LivingEntity e : client.level.getEntitiesOfClass(LivingEntity.class, box, ent -> ent instanceof Enemy)) {
			count++;
		}
		if (count != cachedCount) {
			cachedCount = count;
			cachedText = "Hostiles: " + count;
		}
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		int x = client.getWindow().getGuiScaledWidth() - 130;
		int y = 260;
		GlassRenderer.hudPanel(graphics, x, y, 122, 22, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, cachedText, x + 8, y + 7, Theme.CYAN, false);
	}
}
