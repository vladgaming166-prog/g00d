package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;

/**
 * Private-testing reach extension. Value is read by mixins / auras.
 */
public final class Reach extends Module {
	private static volatile double currentReach = 3.0;
	private static volatile boolean entityEnabled = false;
	private static volatile boolean blockEnabled = false;

	private final NumberSetting reach = addSetting(new NumberSetting("Reach", "Entity/block reach for private testing", 3.0, 3.0, 6.0, 0.1));
	private final BooleanSetting entities = addSetting(new BooleanSetting("Entities", "Apply to entity interaction range", true));
	private final BooleanSetting blocks = addSetting(new BooleanSetting("Blocks", "Apply to block interaction range", false));

	public Reach() {
		super("Reach", "Extended reach for private singleplayer testing", Category.COMBAT, UiCategory.PVP_GOD);
	}

	public static double getReach() {
		return currentReach;
	}

	public static boolean isEntityReachEnabled() {
		return entityEnabled;
	}

	public static boolean isBlockReachEnabled() {
		return blockEnabled;
	}

	@Override
	public void onEnable() {
		sync();
	}

	@Override
	public void onDisable() {
		entityEnabled = false;
		blockEnabled = false;
		currentReach = 3.0;
	}

	@Override
	public void onTick(Minecraft client) {
		sync();
	}

	private void sync() {
		currentReach = reach.getValue();
		entityEnabled = isEnabled() && entities.get();
		blockEnabled = isEnabled() && blocks.get();
	}
}
