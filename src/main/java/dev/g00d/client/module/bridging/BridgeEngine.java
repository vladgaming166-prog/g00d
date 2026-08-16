package dev.g00d.client.module.bridging;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Deterministic bridging state machine for private/testing use.
 * Separates selection, alignment, placement, and safety from module wrappers.
 */
public final class BridgeEngine {
	public enum State {
		IDLE, ALIGN, SELECT_BLOCK, MOVE, PLACE, JUMP, VERIFY, CONTINUE
	}

	public enum Mode {
		NORMAL, FAST, SPEED, NINJA, BREEZILY, TELLY, GOD, DIAGONAL, ASSIST, SCAFFOLD
	}

	private State state = State.IDLE;
	private Mode mode = Mode.NORMAL;
	private long placeDelayMs = 50;
	private long jumpDelayMs = 0;
	private long sneakDelayMs = 0;
	private boolean sprint = false;
	private boolean sneakOnEdge = true;
	private boolean safety = true;
	private boolean rotate = true;
	private float pitch = 76f;
	private float rotationSpeed = 0.45f;
	private long lastPlaceMs;
	private long lastJumpMs;
	private long stateEnteredMs;
	private int placed;
	private long startMs = System.currentTimeMillis();
	private BlockPos lastPlaced;

	public BridgeEngine mode(Mode mode) {
		this.mode = mode;
		applyDefaults();
		return this;
	}

	public BridgeEngine delay(long ms) {
		this.placeDelayMs = ms;
		return this;
	}

	public BridgeEngine jumpTiming(long ms) {
		this.jumpDelayMs = ms;
		return this;
	}

	public BridgeEngine sneakTiming(long ms) {
		this.sneakDelayMs = ms;
		return this;
	}

	public BridgeEngine sprint(boolean v) {
		this.sprint = v;
		return this;
	}

	public BridgeEngine sneakOnEdge(boolean v) {
		this.sneakOnEdge = v;
		return this;
	}

	public BridgeEngine safety(boolean v) {
		this.safety = v;
		return this;
	}

	public BridgeEngine rotate(boolean v) {
		this.rotate = v;
		return this;
	}

	public BridgeEngine pitch(float pitch) {
		this.pitch = pitch;
		return this;
	}

	public BridgeEngine rotationSpeed(float speed) {
		this.rotationSpeed = Mth.clamp(speed, 0.05f, 1.0f);
		return this;
	}

	public State getState() {
		return state;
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
		lastPlaced = null;
		enter(State.IDLE);
	}

	public void tick(Minecraft client) {
		if (client.player == null || client.gameMode == null || client.level == null) {
			enter(State.IDLE);
			return;
		}
		LocalPlayer player = client.player;

		switch (state) {
			case IDLE -> enter(State.SELECT_BLOCK);
			case SELECT_BLOCK -> {
				if (!ensureBlockSelected(player)) {
					return;
				}
				enter(State.ALIGN);
			}
			case ALIGN -> {
				if (rotate) {
					smoothPitch(player, pitch);
				}
				if (sprint) {
					player.setSprinting(true);
				}
				applyEdgeSneak(player);
				enter(State.PLACE);
			}
			case PLACE -> {
				if (!canPlace()) {
					return;
				}
				if (tryPlace(client)) {
					lastPlaceMs = System.currentTimeMillis();
					placed++;
					enter(mode == Mode.TELLY || mode == Mode.GOD ? State.JUMP : State.VERIFY);
				} else {
					enter(State.CONTINUE);
				}
			}
			case JUMP -> {
				if (System.currentTimeMillis() - stateEnteredMs >= jumpDelayMs) {
					if (player.onGround()) {
						player.jumpFromGround();
						lastJumpMs = System.currentTimeMillis();
					}
					enter(State.VERIFY);
				}
			}
			case VERIFY, CONTINUE -> {
				if (safety && isAboutToFall(player)) {
					player.setShiftKeyDown(true);
				}
				enter(State.SELECT_BLOCK);
			}
			default -> enter(State.IDLE);
		}
	}

	private void applyDefaults() {
		switch (mode) {
			case FAST, SPEED -> {
				placeDelayMs = 30;
				sprint = true;
				sneakOnEdge = false;
				pitch = 78f;
				jumpDelayMs = 0;
			}
			case NINJA -> {
				placeDelayMs = 40;
				sprint = true;
				sneakOnEdge = true;
				pitch = 79f;
			}
			case BREEZILY -> {
				placeDelayMs = 35;
				sprint = true;
				sneakOnEdge = false;
				pitch = 77f;
			}
			case TELLY -> {
				placeDelayMs = 45;
				sprint = true;
				jumpDelayMs = 20;
				pitch = 70f;
			}
			case GOD -> {
				placeDelayMs = 25;
				sprint = true;
				jumpDelayMs = 10;
				sneakOnEdge = false;
				pitch = 74f;
			}
			case DIAGONAL -> {
				placeDelayMs = 40;
				sprint = true;
				pitch = 76f;
			}
			case SCAFFOLD, ASSIST -> {
				placeDelayMs = 50;
				sprint = false;
				sneakOnEdge = true;
				pitch = 80f;
			}
			default -> {
				placeDelayMs = 55;
				sprint = false;
				sneakOnEdge = true;
				pitch = 75f;
			}
		}
	}

	private void enter(State next) {
		if (state != next) {
			state = next;
			stateEnteredMs = System.currentTimeMillis();
		}
	}

	private boolean canPlace() {
		return System.currentTimeMillis() - lastPlaceMs >= placeDelayMs;
	}

	private boolean ensureBlockSelected(LocalPlayer player) {
		if (player.getMainHandItem().getItem() instanceof BlockItem) {
			return true;
		}
		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i).getItem() instanceof BlockItem) {
				player.getInventory().setSelectedSlot(i);
				return true;
			}
		}
		return false;
	}

	private void smoothPitch(LocalPlayer player, float target) {
		player.setXRot(Mth.rotLerp(rotationSpeed, player.getXRot(), target));
	}

	private void applyEdgeSneak(LocalPlayer player) {
		if (!sneakOnEdge) {
			if (sneakDelayMs <= 0) {
				player.setShiftKeyDown(false);
			}
			return;
		}
		player.setShiftKeyDown(isNearEdge(player));
	}

	private boolean tryPlace(Minecraft client) {
		LocalPlayer player = client.player;
		HitResult hit = client.hitResult;
		if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
			BlockPos placeAgainst = blockHit.getBlockPos();
			if (lastPlaced != null && lastPlaced.equals(placeAgainst) && mode != Mode.SCAFFOLD) {
				// Prefer placing on adjacent faces while bridging
			}
			var result = client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, blockHit);
			if (result.consumesAction()) {
				player.swing(InteractionHand.MAIN_HAND);
				lastPlaced = placeAgainst.relative(blockHit.getDirection());
				return true;
			}
		}

		// Scaffold-style: place under feet when air below
		BlockPos below = player.blockPosition().below();
		BlockState state = client.level.getBlockState(below);
		if (state.isAir()) {
			BlockPos support = below.below();
			if (!client.level.getBlockState(support).isAir()) {
				BlockHitResult synthetic = new BlockHitResult(
					Vec3.atCenterOf(support).add(0, 0.5, 0),
					Direction.UP,
					support,
					false
				);
				var result = client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, synthetic);
				if (result.consumesAction()) {
					player.swing(InteractionHand.MAIN_HAND);
					lastPlaced = below;
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isNearEdge(LocalPlayer player) {
		double x = player.getX() - Math.floor(player.getX());
		double z = player.getZ() - Math.floor(player.getZ());
		return x < 0.28 || x > 0.72 || z < 0.28 || z > 0.72;
	}

	private static boolean isAboutToFall(LocalPlayer player) {
		return player.getDeltaMovement().y < -0.08 && !player.onGround();
	}
}
