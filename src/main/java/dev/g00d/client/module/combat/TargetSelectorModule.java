package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class TargetSelectorModule extends Module {
	private static volatile LivingEntity currentTarget;
	private static volatile double sharedRange = 6.0;
	private static volatile double sharedFov = 180.0;
	private static volatile String sharedPriority = "Distance";
	private static volatile boolean players = true;
	private static volatile boolean mobs = true;
	private static volatile boolean animals = false;
	private static volatile boolean friends = false;

	private final NumberSetting range = addSetting(new NumberSetting("Range", "Shared target range", 6.0, 1.0, 12.0, 0.1));
	private final NumberSetting fov = addSetting(new NumberSetting("FOV", "Shared FOV", 180.0, 10.0, 360.0, 1.0));
	private final ModeSetting priority = addSetting(new ModeSetting("Priority", "Shared priority", "Distance", "Distance", "Health", "Angle"));
	private final BooleanSetting targetPlayers = addSetting(new BooleanSetting("Players", "Target players", true));
	private final BooleanSetting targetMobs = addSetting(new BooleanSetting("Mobs", "Target mobs", true));
	private final BooleanSetting targetAnimals = addSetting(new BooleanSetting("Animals", "Target animals", false));
	private final BooleanSetting targetFriends = addSetting(new BooleanSetting("Friends", "Allow friends", false));

	private final dev.g00d.client.target.TargetSelector selector = new dev.g00d.client.target.TargetSelector();

	public TargetSelectorModule() {
		super("Target Selector", "Shared targeting preferences for combat modules", Category.COMBAT, UiCategory.PVP_GOD);
	}

	public static LivingEntity getCurrentTarget() {
		return currentTarget;
	}

	public static double getSharedRange() {
		return sharedRange;
	}

	public static double getSharedFov() {
		return sharedFov;
	}

	@Override
	public void onDisable() {
		currentTarget = null;
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		sharedRange = range.getValue();
		sharedFov = fov.getValue();
		sharedPriority = priority.get();
		players = targetPlayers.get();
		mobs = targetMobs.get();
		animals = targetAnimals.get();
		friends = targetFriends.get();
		selector.range(sharedRange).fov(sharedFov).players(players).mobs(mobs).animals(animals).friends(friends)
			.priority(switch (sharedPriority) {
				case "Health" -> dev.g00d.client.target.TargetSelector.Priority.HEALTH;
				case "Angle" -> dev.g00d.client.target.TargetSelector.Priority.ANGLE;
				default -> dev.g00d.client.target.TargetSelector.Priority.DISTANCE;
			});
		currentTarget = selector.findTarget(client.player, client.level).orElse(null);
	}
}
