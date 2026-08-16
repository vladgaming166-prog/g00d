package dev.g00d.client.module.combat;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TotemPopCounter extends Module {
	private final BooleanSetting hud = addSetting(new BooleanSetting("HUD", "Show pop counts on HUD", true));
	private final Map<UUID, Integer> pops = new HashMap<>();
	private final Map<UUID, Boolean> hadTotem = new HashMap<>();

	public TotemPopCounter() {
		super("Totem Pop Counter", "Track nearby totem pops", Category.COMBAT, UiCategory.PVP_GOD);
	
		enableHudRender();
}

	@Override
	public void onDisable() {
		pops.clear();
		hadTotem.clear();
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.level == null || client.player == null) return;
		for (Player player : client.level.players()) {
			UUID id = player.getUUID();
			boolean has = player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) || player.getMainHandItem().is(Items.TOTEM_OF_UNDYING);
			Boolean prev = hadTotem.get(id);
			if (prev != null && prev && !has && player.hurtTime > 0) {
				pops.merge(id, 1, Integer::sum);
			}
			hadTotem.put(id, has);
		}
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		if (!hud.get()) return;
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		int y = 60;
		GlassRenderer.hudPanel(graphics, 8, y, 120, 18 + pops.size() * 12, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Totem Pops", 14, y + 4, Theme.CYAN, false);
		int row = y + 16;
		for (var entry : pops.entrySet()) {
			String name = entry.getKey().toString().substring(0, 8);
			for (Player p : client.level.players()) {
				if (p.getUUID().equals(entry.getKey())) {
					name = p.getGameProfile().name();
					break;
				}
			}
			graphics.drawString(client.font, name + ": " + entry.getValue(), 14, row, Theme.TEXT, false);
			row += 12;
		}
	}
}
