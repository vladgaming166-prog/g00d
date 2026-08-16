package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class Criticals extends Module {
	private final ModeSetting mode = addSetting(new ModeSetting("Mode", "Crit timing mode", "Strict", "Strict", "Smart", "Off"));
	private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players Only", "Only gate crits vs players", false));

	public Criticals() {
		super("Criticals", "Only attack when fall distance allows criticals", Category.COMBAT, UiCategory.PVP_GOD);
	}

	public boolean allowsAttack(Minecraft client, Entity target) {
		if (!isEnabled() || client.player == null) return true;
		if (mode.is("Off")) return true;
		if (playersOnly.get() && !(target instanceof net.minecraft.world.entity.player.Player)) return true;
		if (!(target instanceof LivingEntity)) return true;
		if (mode.is("Strict")) {
			return client.player.fallDistance > 0.0F && !client.player.onGround() && !client.player.isInWater() && !client.player.onClimbable();
		}
		// Smart: prefer crit when falling, otherwise allow
		if (client.player.fallDistance > 0.0F && !client.player.onGround()) return true;
		return client.player.onGround() || client.player.getDeltaMovement().y < -0.08;
	}

	@Override
	public void onTick(Minecraft client) {
		// Logic is consumed by auras via allowsAttack; keep module stateful.
	}
}
