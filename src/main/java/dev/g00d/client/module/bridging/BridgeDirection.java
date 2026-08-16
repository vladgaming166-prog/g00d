package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;

public final class BridgeDirection extends Module {
	private final ModeSetting facing = addSetting(new ModeSetting("Facing", "Preferred axis", "Look", "Look", "North", "South", "East", "West"));

	public BridgeDirection() {
		super("Bridge Direction", "Lock yaw to cardinal bridge direction", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		Direction dir = switch (facing.get()) {
			case "North" -> Direction.NORTH;
			case "South" -> Direction.SOUTH;
			case "East" -> Direction.EAST;
			case "West" -> Direction.WEST;
			default -> client.player.getDirection();
		};
		client.player.setYRot(dir.toYRot());
	}
}
