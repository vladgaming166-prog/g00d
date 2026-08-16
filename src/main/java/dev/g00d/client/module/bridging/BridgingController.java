package dev.g00d.client.module.bridging;

import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class BridgingController {
	public enum Style {
		NORMAL, FAST, SPEED, BREEZILY, NINJA, TELLY, GOD, DIAGONAL, SAFE, SCAFFOLD
	}

	private final Timer placeTimer = new Timer();
	private Style style = Style.NORMAL;
	private long placeDelayMs = 50;
	private boolean sneakOnEdge = true;
	private boolean autoPlace = true;
	private boolean rotateDown = false;
	private float pitchOverride = 75f;
	private boolean sprint = false;
	private int placed;
	private long startMs = System.currentTimeMillis();

	public BridgingController style(Style style) {
		this.style = style;
		applyStyleDefaults();
		return this;
	}

	public BridgingController delay(long ms) {
		this.placeDelayMs = ms;
		return this;
	}

	public BridgingController sneakOnEdge(boolean v) {
		this.sneakOnEdge = v;
		return this;
	}

	public BridgingController autoPlace(boolean v) {
		this.autoPlace = v;
		return this;
	}

	public BridgingController rotateDown(boolean v) {
		this.rotateDown = v;
		return this;
	}

	public BridgingController pitch(float pitch) {
		this.pitchOverride = pitch;
		return this;
	}

	public BridgingController sprint(boolean v) {
		this.sprint = v;
		return this;
	}

	public int getPlaced() {
		return placed;
	}

	public double getBlocksPerSecond() {
		double sec = Math.max(0.001, (System.currentTimeMillis() - startMs) / 1000.0);
		return placed / sec;
	}

	public void resetStats() {
		placed = 0;
		startMs = System.currentTimeMillis();
	}

	private void applyStyleDefaults() {
		switch (style) {
			case FAST, SPEED -> {
				placeDelayMs = 25;
				sprint = true;
				sneakOnEdge = false;
				rotateDown = true;
				pitchOverride = 78f;
			}
			case BREEZILY -> {
				placeDelayMs = 30;
				sprint = true;
				sneakOnEdge = false;
				rotateDown = true;
				pitchOverride = 76f;
			}
			case NINJA -> {
				placeDelayMs = 35;
				sprint = true;
				sneakOnEdge = true;
				rotateDown = true;
				pitchOverride = 79f;
			}
			case TELLY -> {
				placeDelayMs = 40;
				sprint = true;
				sneakOnEdge = false;
				rotateDown = true;
				pitchOverride = 70f;
			}
			case GOD -> {
				placeDelayMs = 20;
				sprint = true;
				sneakOnEdge = false;
				rotateDown = true;
				pitchOverride = 77f;
			}
			case DIAGONAL -> {
				placeDelayMs = 35;
				sprint = false;
				sneakOnEdge = true;
				rotateDown = true;
				pitchOverride = 75f;
			}
			case SAFE -> {
				placeDelayMs = 60;
				sprint = false;
				sneakOnEdge = true;
				rotateDown = true;
				pitchOverride = 80f;
			}
			case SCAFFOLD -> {
				placeDelayMs = 40;
				sprint = false;
				sneakOnEdge = true;
				autoPlace = true;
				rotateDown = true;
				pitchOverride = 82f;
			}
			default -> {
				placeDelayMs = 50;
				sprint = false;
				sneakOnEdge = true;
				rotateDown = false;
			}
		}
	}

	public void tick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		boolean holdingBlock = client.player.getMainHandItem().getItem() instanceof BlockItem
			|| client.player.getOffhandItem().getItem() instanceof BlockItem;
		if (!holdingBlock) return;

		if (rotateDown) {
			client.player.setXRot(pitchOverride);
		}
		if (sprint && client.player.input.hasForwardImpulse()) {
			client.player.setSprinting(true);
		}

		boolean onEdge = isNearEdge(client);
		if (sneakOnEdge && onEdge) {
			client.player.setShiftKeyDown(true);
			var keys = client.player.input.keyPresses;
			client.player.input.keyPresses = new net.minecraft.world.entity.player.Input(
				keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), true, keys.sprint());
		}

		if (!autoPlace) return;
		if (!placeTimer.hasElapsed(placeDelayMs)) return;

		InteractionHand hand = client.player.getMainHandItem().getItem() instanceof BlockItem
			? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;

		if (client.hitResult instanceof BlockHitResult bhr && client.hitResult.getType() == HitResult.Type.BLOCK) {
			if (tryPlace(client, hand, bhr)) {
				placeTimer.reset();
				placed++;
				return;
			}
		}

		// Scaffold: place beneath/behind when edge detected
		if (style == Style.SCAFFOLD || onEdge) {
			BlockPos below = client.player.blockPosition().below();
			if (client.level.getBlockState(below).isAir()) {
				BlockPos support = below.below();
				if (!client.level.getBlockState(support).isAir()) {
					Vec3 hit = Vec3.atCenterOf(support).add(0, 0.5, 0);
					BlockHitResult synthetic = new BlockHitResult(hit, Direction.UP, support, false);
					if (tryPlace(client, hand, synthetic)) {
						placeTimer.reset();
						placed++;
					}
				}
			}
		}
	}

	private boolean tryPlace(Minecraft client, InteractionHand hand, BlockHitResult hit) {
		BlockPos placePos = hit.getBlockPos().relative(hit.getDirection());
		BlockState state = client.level.getBlockState(placePos);
		if (!state.canBeReplaced()) return false;
		client.gameMode.useItemOn(client.player, hand, hit);
		client.player.swing(hand);
		return true;
	}

	public static boolean isNearEdge(Minecraft client) {
		if (client.player == null || client.level == null) return false;
		if (!client.player.onGround()) return false;
		BlockPos below = BlockPos.containing(client.player.getX(), client.player.getY() - 0.05, client.player.getZ());
		if (client.level.getBlockState(below).isAir()) return true;
		double px = client.player.getX();
		double pz = client.player.getZ();
		double fx = px - Math.floor(px);
		double fz = pz - Math.floor(pz);
		double edge = 0.2;
		boolean near = fx < edge || fx > 1.0 - edge || fz < edge || fz > 1.0 - edge;
		if (!near) return false;
		Direction look = client.player.getDirection();
		BlockPos ahead = below.relative(look);
		return client.level.getBlockState(ahead).isAir();
	}
}
