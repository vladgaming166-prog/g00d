package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;

public final class InventoryMove extends Module {
	private final BooleanSetting sneak = addSetting(new BooleanSetting("Sneak", "Allow sneak in inventories", true));
	private final BooleanSetting jump = addSetting(new BooleanSetting("Jump", "Allow jump in inventories", true));

	public InventoryMove() {
		super("InventoryMove", "Move while inventory screens are open", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (client.screen == null || client.screen instanceof ChatScreen) return;
		// KeyboardInput.tick() reads KeyMapping.isDown() and rebuilds move vector.
		client.player.input.tick();
		if (!jump.get() && client.player.input.keyPresses.jump()) {
			var keys = client.player.input.keyPresses;
			client.player.input.keyPresses = new net.minecraft.world.entity.player.Input(
				keys.forward(), keys.backward(), keys.left(), keys.right(), false, keys.shift(), keys.sprint());
		}
		if (!sneak.get() && client.player.input.keyPresses.shift()) {
			var keys = client.player.input.keyPresses;
			client.player.input.keyPresses = new net.minecraft.world.entity.player.Input(
				keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, keys.sprint());
		}
		if (client.player.input.hasForwardImpulse() && client.player.input.keyPresses.sprint()) {
			client.player.setSprinting(true);
		}
	}
}
