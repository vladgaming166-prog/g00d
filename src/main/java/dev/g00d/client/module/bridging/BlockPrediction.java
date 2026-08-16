package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class BlockPrediction extends Module {
	private final NumberSetting ahead = addSetting(new NumberSetting("Ahead", "Blocks ahead to pre-place", 1.0, 1.0, 3.0, 1.0));

	public BlockPrediction() {
		super("Block Prediction", "Pre-place blocks in movement direction", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null || client.level == null) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)) return;
		Direction dir = client.player.getDirection();
		BlockPos target = client.player.blockPosition().relative(dir, ahead.getInt()).below();
		if (!client.level.getBlockState(target).isAir()) return;
		BlockPos support = target.relative(dir.getOpposite());
		if (client.level.getBlockState(support).isAir()) support = target.below();
		if (client.level.getBlockState(support).isAir()) return;
		Vec3 hit = Vec3.atCenterOf(support);
		client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, dir, support, false));
		client.player.swing(InteractionHand.MAIN_HAND);
	}
}
