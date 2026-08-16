package dev.g00d.client.target;

import dev.g00d.client.G00DClient;
import dev.g00d.client.module.combat.Hitbox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public final class TargetSelector {
	public enum Priority {
		HEALTH,
		DISTANCE,
		ANGLE
	}

	private double range = 6.0;
	private double fov = 180.0;
	private boolean players = true;
	private boolean mobs = true;
	private boolean animals = false;
	private boolean friends = false;
	private boolean invisible = false;
	private Priority priority = Priority.DISTANCE;

	public TargetSelector range(double range) {
		this.range = range;
		return this;
	}

	public TargetSelector fov(double fov) {
		this.fov = fov;
		return this;
	}

	public TargetSelector players(boolean players) {
		this.players = players;
		return this;
	}

	public TargetSelector mobs(boolean mobs) {
		this.mobs = mobs;
		return this;
	}

	public TargetSelector animals(boolean animals) {
		this.animals = animals;
		return this;
	}

	public TargetSelector friends(boolean friends) {
		this.friends = friends;
		return this;
	}

	public TargetSelector invisible(boolean invisible) {
		this.invisible = invisible;
		return this;
	}

	public TargetSelector priority(Priority priority) {
		this.priority = priority;
		return this;
	}

	public Optional<LivingEntity> findTarget(LocalPlayer player, Level world) {
		if (player == null || world == null) {
			return Optional.empty();
		}
		double expand = Hitbox.getExpand();
		AABB box = player.getBoundingBox().inflate(range + expand);
		return world.getEntitiesOfClass(LivingEntity.class, box, entity -> isValid(player, entity)).stream()
			.min(comparator(player));
	}

	private boolean isValid(LocalPlayer player, LivingEntity entity) {
		if (entity == player || !entity.isAlive() || entity.isRemoved()) {
			return false;
		}
		if (!invisible && entity.isInvisible()) {
			return false;
		}
		double expand = Hitbox.getExpand();
		double distance = player.distanceTo(entity);
		if (distance > range + expand) {
			return false;
		}
		if (angleTo(player, entity) > fov * 0.5) {
			return false;
		}
		if (entity instanceof Player other) {
			if (!players) {
				return false;
			}
			if (!friends && G00DClient.get() != null && G00DClient.get().friends().isFriend(other)) {
				return false;
			}
			return true;
		}
		if (entity instanceof Animal) {
			return animals;
		}
		if (entity instanceof Enemy) {
			return mobs;
		}
		return mobs;
	}

	private Comparator<LivingEntity> comparator(LocalPlayer player) {
		return switch (priority) {
			case HEALTH -> Comparator.comparingDouble(LivingEntity::getHealth);
			case ANGLE -> Comparator.comparingDouble(e -> angleTo(player, e));
			case DISTANCE -> Comparator.comparingDouble(player::distanceTo);
		};
	}

	private static double angleTo(LocalPlayer player, Entity entity) {
		Vec3 look = player.getViewVector(1.0f);
		Vec3 to = entity.getEyePosition().subtract(player.getEyePosition()).normalize();
		double dot = Mth.clamp(look.dot(to), -1.0, 1.0);
		return Math.toDegrees(Math.acos(dot));
	}
}
