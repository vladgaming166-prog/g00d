package dev.g00d.client.module.combat;

import dev.g00d.client.G00DClient;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class TriggerBot extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Reaction delay ms", 30.0, 0.0, 500.0, 5.0));
	private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players Only", "Only trigger on players", true));
	private final BooleanSetting critOnly = addSetting(new BooleanSetting("Crit Only", "Only when falling for crits", false));
	private final BooleanSetting weaponOnly = addSetting(new BooleanSetting("Weapon Only", "Require a held weapon", false));
	private final Timer timer = new Timer();

	public TriggerBot() {
		super("Trigger Bot", "Attack when crosshair is on a valid target", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (!(client.crosshairPickEntity instanceof LivingEntity living)) return;
		if (playersOnly.get() && !(living instanceof Player)) return;
		if (critOnly.get() && !(client.player.fallDistance > 0.0F && !client.player.onGround())) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		var crits = G00DClient.get() != null ? G00DClient.get().modules().getByName("Criticals") : null;
		if (crits instanceof Criticals criticals && !criticals.allowsAttack(client, living)) return;
		client.gameMode.attack(client.player, living);
		client.player.swing(InteractionHand.MAIN_HAND);
		timer.reset();
	}
}
