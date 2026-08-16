package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class AutoBlock extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Activate when target within range", 4.0, 1.0, 8.0, 0.1));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Re-raise delay ms", 50.0, 0.0, 500.0, 5.0));
	private final BooleanSetting requireShield = addSetting(new BooleanSetting("Require Shield", "Only with shield in offhand/main", true));
	private final Timer timer = new Timer();
	private final TargetSelector selector = new TargetSelector();

	public AutoBlock() {
		super("Auto Block", "Raise shield when a target is nearby", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		boolean hasShield = client.player.getOffhandItem().is(Items.SHIELD) || client.player.getMainHandItem().is(Items.SHIELD);
		if (requireShield.get() && !hasShield) return;
		selector.range(range.getValue()).fov(180).players(true).mobs(true).animals(false).friends(false);
		if (selector.findTarget(client.player, client.level).isEmpty()) {
			if (client.player.isUsingItem()) client.player.stopUsingItem();
			return;
		}
		if (!timer.hasElapsed(delay.getLong())) return;
		InteractionHand hand = client.player.getOffhandItem().is(Items.SHIELD) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		if (!client.player.isUsingItem()) {
			client.gameMode.useItem(client.player, hand);
			timer.reset();
		}
	}
}
