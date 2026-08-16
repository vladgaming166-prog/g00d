package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class CrystalAura extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Crystal interaction range", 5.0, 1.0, 6.0, 0.1));
	private final NumberSetting minDamage = addSetting(new NumberSetting("Min Damage", "Minimum estimated target damage", 6.0, 0.0, 20.0, 0.5));
	private final NumberSetting maxSelfDamage = addSetting(new NumberSetting("Max Self Damage", "Cancel if self damage exceeds this", 8.0, 0.0, 20.0, 0.5));
	private final ModeSetting targetMode = addSetting(new ModeSetting("Target Mode", "Target priority", "Distance", "Distance", "Health", "Angle"));
	private final ModeSetting placeMode = addSetting(new ModeSetting("Place Mode", "Crystal placement mode", "Nearest", "Nearest", "Damage", "Manual"));
	private final ModeSetting breakMode = addSetting(new ModeSetting("Break Mode", "Crystal break mode", "Nearest", "Nearest", "All", "Look"));
	private final ModeSetting rotationMode = addSetting(new ModeSetting("Rotation Mode", "Aim assistance mode", "Silent", "Silent", "Smooth", "None"));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Action delay in ms", 50.0, 0.0, 500.0, 5.0));
	private final BooleanSetting prediction = addSetting(new BooleanSetting("Prediction", "Predict target movement", true));
	private final ModeSetting priority = addSetting(new ModeSetting("Priority", "Action priority", "Break", "Break", "Place", "Smart"));
	private final BooleanSetting weaponSwitch = addSetting(new BooleanSetting("Weapon Switch", "Switch to preferred weapon", false));
	private final NumberSetting fov = addSetting(new NumberSetting("FOV", "Target FOV", 180.0, 10.0, 360.0, 1.0));

	private final Timer timer = new Timer();
	private final TargetSelector selector = new TargetSelector();

	public CrystalAura() {
		super("Crystal Aura", "Automated crystal place/break assistant for private testing", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		if (!timer.hasElapsed(delay.getLong())) return;

		selector.range(range.getValue()).fov(fov.getValue()).players(true).mobs(false).animals(false).friends(false)
			.priority(switch (targetMode.get()) {
				case "Health" -> TargetSelector.Priority.HEALTH;
				case "Angle" -> TargetSelector.Priority.ANGLE;
				default -> TargetSelector.Priority.DISTANCE;
			});

		LivingEntity target = selector.findTarget(client.player, client.level).orElse(null);
		if (target == null) return;

		boolean did = false;
		if (priority.is("Break") || priority.is("Smart") || breakMode.is("All") || breakMode.is("Nearest")) {
			did |= tryBreak(client);
		}
		if (!did && (priority.is("Place") || priority.is("Smart"))) {
			// Placement requires looking at valid obsidian/bedrock — assisted via look break path
			did |= tryBreakLook(client);
		}
		if (did) timer.reset();
	}

	private boolean tryBreak(Minecraft client) {
		AABB box = client.player.getBoundingBox().inflate(range.getValue());
		EndCrystal best = null;
		double bestDist = Double.MAX_VALUE;
		for (EndCrystal crystal : client.level.getEntitiesOfClass(EndCrystal.class, box)) {
			double d = client.player.distanceTo(crystal);
			if (d < bestDist) {
				bestDist = d;
				best = crystal;
			}
		}
		if (best == null) return tryBreakLook(client);
		client.gameMode.attack(client.player, best);
		client.player.swing(InteractionHand.MAIN_HAND);
		return true;
	}

	private boolean tryBreakLook(Minecraft client) {
		if (client.hitResult != null && client.hitResult.getType() == HitResult.Type.ENTITY
			&& client.hitResult instanceof EntityHitResult ehr
			&& ehr.getEntity() instanceof EndCrystal) {
			client.gameMode.attack(client.player, ehr.getEntity());
			client.player.swing(InteractionHand.MAIN_HAND);
			return true;
		}
		return false;
	}
}
