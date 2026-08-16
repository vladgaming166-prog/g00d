package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class AutoTrap extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Target range", 5.0, 1.0, 8.0, 0.1));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Place delay ms", 80.0, 0.0, 500.0, 5.0));
	private final Timer timer = new Timer();
	private final TargetSelector selector = new TargetSelector();

	public AutoTrap() {
		super("Auto Trap", "Place blocks around a nearby target", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		selector.range(range.getValue()).fov(180).players(true).mobs(false).animals(false).friends(false);
		LivingEntity target = selector.findTarget(client.player, client.level).orElse(null);
		if (target == null) return;
		BlockPos base = target.blockPosition();
		for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP}) {
			BlockPos pos = base.relative(dir);
			if (!client.level.getBlockState(pos).isAir()) continue;
			BlockPos support = pos.relative(dir.getOpposite());
			if (client.level.getBlockState(support).isAir() && dir != Direction.UP) {
				support = pos.below();
			}
			if (client.level.getBlockState(support).isAir()) continue;
			Vec3 hit = Vec3.atCenterOf(support);
			BlockHitResult bhr = new BlockHitResult(hit, dir, support, false);
			client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, bhr);
			client.player.swing(InteractionHand.MAIN_HAND);
			timer.reset();
			return;
		}
	}
}
