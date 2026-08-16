package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class ShieldAssist extends Module {
	private final NumberSetting holdMs = addSetting(new NumberSetting("Hold Ms", "Minimum shield hold time", 200.0, 50.0, 1000.0, 10.0));
	private final BooleanSetting onAttackKey = addSetting(new BooleanSetting("With Attack", "Raise while attack key held near entity", true));

	public ShieldAssist() {
		super("Shield Assist", "Helps raise and hold a shield", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		boolean hasShield = client.player.getOffhandItem().is(Items.SHIELD) || client.player.getMainHandItem().is(Items.SHIELD);
		if (!hasShield) return;
		if (onAttackKey.get() && client.options.keyAttack.isDown() && client.crosshairPickEntity != null) {
			InteractionHand hand = client.player.getOffhandItem().is(Items.SHIELD) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
			if (!client.player.isUsingItem()) {
				client.gameMode.useItem(client.player, hand);
			}
		}
	}
}
