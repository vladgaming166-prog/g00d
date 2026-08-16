package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;

public final class SafeWalk extends Module {
	private final BooleanSetting onlyGround = addSetting(new BooleanSetting("Ground Only", "Only sneak near edges on ground", true));

	public SafeWalk() {
		super("SafeWalk", "Sneak near block edges to avoid falling", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		if (onlyGround.get() && !client.player.onGround()) return;
		AABB box = client.player.getBoundingBox();
		BlockPos below = BlockPos.containing(client.player.getX(), client.player.getY() - 0.1, client.player.getZ());
		boolean edge = client.level.getBlockState(below).isAir();
		if (!edge) {
			double inset = 0.05;
			edge = client.level.noCollision(client.player, box.move(0, -0.05, 0).deflate(inset, 0, inset));
		}
		if (edge) {
			Input keys = client.player.input.keyPresses;
			client.player.input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint());
			client.player.setShiftKeyDown(true);
		}
	}
}
