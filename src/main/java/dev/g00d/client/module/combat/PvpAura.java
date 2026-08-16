package dev.g00d.client.module.combat;

import dev.g00d.client.G00DClient;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetManager;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class PvpAura extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Attack range", 4.2, 1.0, 6.0, 0.1));
	private final NumberSetting fov = addSetting(new NumberSetting("FOV", "Field of view filter", 90.0, 10.0, 360.0, 1.0));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Attack delay ms", 50.0, 0.0, 1000.0, 5.0));
	private final ModeSetting priority = addSetting(new ModeSetting("Priority", "Target priority", "Distance", "Distance", "Health", "Angle"));
	private final BooleanSetting players = addSetting(new BooleanSetting("Players", "Target players", true));
	private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", "Target hostile mobs", false));
	private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", "Target animals", false));
	private final BooleanSetting targetFriends = addSetting(new BooleanSetting("Friends", "Allow targeting friends", false));
	private final BooleanSetting invisibles = addSetting(new BooleanSetting("Invisibles", "Target invisible entities", false));
	private final BooleanSetting requireLos = addSetting(new BooleanSetting("Line of Sight", "Require clear line of sight", true));
	private final Timer timer = new Timer();

	public PvpAura() {
		super("PvP Aura", "Attack nearby players automatically", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;

		TargetManager.get().configure(
			range.getValue(), fov.getValue(), players.get(), mobs.get(), animals.get(),
			targetFriends.get(), invisibles.get(),
			switch (priority.get()) {
				case "Health" -> TargetManager.Priority.HEALTH;
				case "Angle" -> TargetManager.Priority.ANGLE;
				default -> TargetManager.Priority.DISTANCE;
			}
		).setScanIntervalMs(0);

		LivingEntity target = TargetManager.get().findNow(client.player, client.level).orElse(null);
		if (target == null) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		if (client.player.distanceTo(target) > range.getValue()) return;
		if (requireLos.get() && !client.player.hasLineOfSight(target)) return;
		var crits = G00DClient.get() != null ? G00DClient.get().modules().getByName("Criticals") : null;
		if (crits instanceof Criticals criticals && !criticals.allowsAttack(client, target)) return;
		client.gameMode.attack(client.player, target);
		client.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
		timer.reset();
	}
}
