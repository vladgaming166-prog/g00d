package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class AutoClicker extends Module {
	private final NumberSetting cps = addSetting(new NumberSetting("CPS", "Clicks per second", 10.0, 1.0, 20.0, 0.5));
	private final ModeSetting button = addSetting(new ModeSetting("Button", "Mouse button", "Left", "Left", "Right", "Both"));
	private final BooleanSetting onlyWeapon = addSetting(new BooleanSetting("Weapons Only", "Only click while holding a weapon", false));
	private final BooleanSetting requireTarget = addSetting(new BooleanSetting("Require Target", "Only left-click when looking at an entity", true));
	private final BooleanSetting holdOnly = addSetting(new BooleanSetting("While Holding", "Only click while attack/use key is held", true));
	private final Timer timer = new Timer();

	public AutoClicker() {
		super("Auto Clicker", "Configurable click assistant", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		long interval = (long) (1000.0 / Math.max(0.5, cps.getValue()));
		if (!timer.hasElapsed(interval)) return;

		boolean left = button.is("Left") || button.is("Both");
		boolean right = button.is("Right") || button.is("Both");

		if (holdOnly.get()) {
			boolean attackDown = client.options.keyAttack.isDown();
			boolean useDown = client.options.keyUse.isDown();
			if (button.is("Left") && !attackDown) return;
			if (button.is("Right") && !useDown) return;
			if (button.is("Both") && !attackDown && !useDown) return;
		}

		if (onlyWeapon.get()) {
			ItemStack stack = client.player.getMainHandItem();
			if (!stack.is(ItemTags.SWORDS) && !stack.is(ItemTags.AXES)) return;
		}

		boolean acted = false;
		if (left) {
			if (client.crosshairPickEntity != null) {
				client.gameMode.attack(client.player, client.crosshairPickEntity);
				client.player.swing(InteractionHand.MAIN_HAND);
				acted = true;
			} else if (!requireTarget.get()) {
				client.player.swing(InteractionHand.MAIN_HAND);
				acted = true;
			}
		}
		if (right) {
			client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
			acted = true;
		}
		if (acted) timer.reset();
	}
}
