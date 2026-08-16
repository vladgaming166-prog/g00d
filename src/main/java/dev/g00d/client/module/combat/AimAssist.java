package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class AimAssist extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Assist range", 4.5, 1.0, 8.0, 0.1));
	private final NumberSetting fov = addSetting(new NumberSetting("FOV", "Activation FOV", 60.0, 5.0, 180.0, 1.0));
	private final NumberSetting speed = addSetting(new NumberSetting("Speed", "Rotation smoothing", 0.35, 0.05, 1.0, 0.05));
	private final ModeSetting priority = addSetting(new ModeSetting("Priority", "Target priority", "Angle", "Angle", "Distance", "Health"));
	private final BooleanSetting playersOnly = addSetting(new BooleanSetting("Players Only", "Only assist toward players", true));
	private final BooleanSetting horizontal = addSetting(new BooleanSetting("Horizontal", "Assist yaw", true));
	private final BooleanSetting vertical = addSetting(new BooleanSetting("Vertical", "Assist pitch", true));

	private final TargetSelector selector = new TargetSelector();

	public AimAssist() {
		super("Aim Assist", "Smooth aim assistance toward nearby targets", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		selector.range(range.getValue()).fov(fov.getValue()).players(true).mobs(!playersOnly.get()).animals(false).friends(false)
			.priority(switch (priority.get()) {
				case "Health" -> TargetSelector.Priority.HEALTH;
				case "Distance" -> TargetSelector.Priority.DISTANCE;
				default -> TargetSelector.Priority.ANGLE;
			});
		LivingEntity target = selector.findTarget(client.player, client.level).orElse(null);
		if (target == null) return;
		Vec3 eyes = client.player.getEyePosition();
		Vec3 aim = target.getEyePosition().subtract(eyes).normalize();
		float yaw = (float) (Mth.atan2(aim.z, aim.x) * (180.0 / Math.PI)) - 90.0F;
		float pitch = (float) (-(Mth.atan2(aim.y, Math.sqrt(aim.x * aim.x + aim.z * aim.z)) * (180.0 / Math.PI)));
		float s = speed.getFloat();
		if (horizontal.get()) {
			client.player.setYRot(Mth.rotLerp(s, client.player.getYRot(), yaw));
		}
		if (vertical.get()) {
			client.player.setXRot(Mth.rotLerp(s, client.player.getXRot(), pitch));
		}
	}
}
