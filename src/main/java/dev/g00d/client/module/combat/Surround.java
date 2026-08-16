package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class Surround extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Place delay ms", 50.0, 0.0, 500.0, 5.0));
	private final BooleanSetting center = addSetting(new BooleanSetting("Center", "Prefer centered feet placement", true));
	private final Timer timer = new Timer();

	public Surround() {
		super("Surround", "Place blocks around your feet", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem) && !(client.player.getOffhandItem().getItem() instanceof BlockItem)) return;
		BlockPos feet = client.player.blockPosition();
		Direction[] dirs = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
		for (Direction dir : dirs) {
			BlockPos target = feet.relative(dir);
			if (!client.level.getBlockState(target).isAir()) continue;
			BlockPos support = target.below();
			if (client.level.getBlockState(support).isAir()) continue;
			InteractionHand hand = client.player.getMainHandItem().getItem() instanceof BlockItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
			Vec3 hit = Vec3.atCenterOf(support).add(dir.getStepX() * 0.5, 0.5, dir.getStepZ() * 0.5);
			BlockHitResult bhr = new BlockHitResult(hit, Direction.UP, support, false);
			client.gameMode.useItemOn(client.player, hand, bhr);
			client.player.swing(hand);
			timer.reset();
			return;
		}
	}
}
