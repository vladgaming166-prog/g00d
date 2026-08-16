package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class HoleFill extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Search range", 4.0, 1.0, 6.0, 0.5));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Fill delay ms", 60.0, 0.0, 500.0, 5.0));
	private final Timer timer = new Timer();

	public HoleFill() {
		super("Hole Fill", "Fill nearby 1x1 holes", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		BlockPos origin = client.player.blockPosition();
		int r = range.getInt();
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				BlockPos pos = origin.offset(x, -1, z);
				if (!isHole(client, pos)) continue;
				BlockPos below = pos.below();
				Vec3 hit = Vec3.atCenterOf(below);
				BlockHitResult bhr = new BlockHitResult(hit, Direction.UP, below, false);
				client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, bhr);
				client.player.swing(InteractionHand.MAIN_HAND);
				timer.reset();
				return;
			}
		}
	}

	private boolean isHole(Minecraft client, BlockPos pos) {
		if (!client.level.getBlockState(pos).isAir()) return false;
		if (!client.level.getBlockState(pos.above()).isAir()) return false;
		for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN}) {
			BlockState state = client.level.getBlockState(pos.relative(dir));
			if (state.isAir()) return false;
		}
		return true;
	}
}
