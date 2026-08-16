package dev.g00d.client.target;

import dev.g00d.client.G00DClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Shared tick-driven target cache. Combat modules should read {@link #current()}
 * instead of scanning the world every tick independently.
 */
public final class TargetManager {
	public enum Priority {
		HEALTH, DISTANCE, ANGLE
	}

	private static final TargetManager INSTANCE = new TargetManager();

	private final List<LivingEntity> candidates = new ArrayList<>(32);
	private LivingEntity current;
	private long lastScanMs;
	private double range = 6.0;
	private double fov = 180.0;
	private boolean players = true;
	private boolean mobs = true;
	private boolean animals = false;
	private boolean friends = false;
	private boolean invisible = false;
	private Priority priority = Priority.DISTANCE;
	private int scanIntervalMs = 50;

	private TargetManager() {
	}

	public static TargetManager get() {
		return INSTANCE;
	}

	public TargetManager configure(double range, double fov, boolean players, boolean mobs, boolean animals,
								   boolean friends, boolean invisible, Priority priority) {
		this.range = range;
		this.fov = fov;
		this.players = players;
		this.mobs = mobs;
		this.animals = animals;
		this.friends = friends;
		this.invisible = invisible;
		this.priority = priority;
		return this;
	}

	public void setScanIntervalMs(int scanIntervalMs) {
		this.scanIntervalMs = Math.max(0, scanIntervalMs);
	}

	public Optional<LivingEntity> current() {
		return Optional.ofNullable(current);
	}

	public LivingEntity getCurrentOrNull() {
		return current;
	}

	public List<LivingEntity> candidates() {
		return candidates;
	}

	/** Call once per client tick from a central place or any combat module. */
	public void tick(Minecraft client) {
		if (client.player == null || client.level == null) {
			current = null;
			candidates.clear();
			return;
		}
		long now = System.currentTimeMillis();
		if (now - lastScanMs < scanIntervalMs) {
			if (current != null && (!current.isAlive() || current.isRemoved()
				|| client.player.distanceTo(current) > range + 1.0)) {
				current = null;
			}
			return;
		}
		lastScanMs = now;
		rescan(client.player, client.level);
	}

	public Optional<LivingEntity> findNow(LocalPlayer player, Level world) {
		rescan(player, world);
		return current();
	}

	private void rescan(LocalPlayer player, Level world) {
		candidates.clear();
		AABB box = player.getBoundingBox().inflate(range);
		List<LivingEntity> found = world.getEntitiesOfClass(LivingEntity.class, box, e -> isValid(player, e));
		candidates.addAll(found);
		current = candidates.stream().min(comparator(player)).orElse(null);
	}

	private boolean isValid(LocalPlayer player, LivingEntity entity) {
		if (entity == player || !entity.isAlive() || entity.isRemoved()) {
			return false;
		}
		if (!invisible && entity.isInvisible()) {
			return false;
		}
		if (entity instanceof Player targetPlayer) {
			if (!players) {
				return false;
			}
			if (!friends && G00DClient.get() != null && G00DClient.get().friends().isFriend(targetPlayer)) {
				return false;
			}
		} else if (entity instanceof Enemy) {
			if (!mobs) {
				return false;
			}
		} else if (entity instanceof Animal) {
			if (!animals) {
				return false;
			}
		} else if (!mobs) {
			return false;
		}
		if (player.distanceTo(entity) > range) {
			return false;
		}
		return withinFov(player, entity);
	}

	private boolean withinFov(LocalPlayer player, LivingEntity entity) {
		if (fov >= 360.0) {
			return true;
		}
		Vec3 look = player.getLookAngle();
		Vec3 to = entity.getEyePosition().subtract(player.getEyePosition()).normalize();
		double angle = Math.toDegrees(Math.acos(Mth.clamp(look.dot(to), -1.0, 1.0)));
		return angle <= fov * 0.5;
	}

	private Comparator<LivingEntity> comparator(LocalPlayer player) {
		return switch (priority) {
			case HEALTH -> Comparator.comparingDouble(LivingEntity::getHealth);
			case ANGLE -> Comparator.comparingDouble(e -> angleTo(player, e));
			case DISTANCE -> Comparator.comparingDouble(player::distanceTo);
		};
	}

	private static double angleTo(LocalPlayer player, LivingEntity entity) {
		Vec3 look = player.getLookAngle();
		Vec3 to = entity.getEyePosition().subtract(player.getEyePosition()).normalize();
		return Math.acos(Mth.clamp(look.dot(to), -1.0, 1.0));
	}
}
