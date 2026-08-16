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

public final class FallProtection extends Module {
	private final NumberSetting fallDistance = addSetting(new NumberSetting("Fall", "Place clutch after fall distance", 2.0, 1.0, 10.0, 0.5));

	public FallProtection() {
		super("Fall Protection", "Attempt clutch place while falling", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null || client.level == null) return;
		if (client.player.onGround() || client.player.fallDistance < fallDistance.getFloat()) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)) return;
		BlockPos below = client.player.blockPosition().below();
		if (!client.level.getBlockState(below).isAir()) return;
		BlockPos support = below.below();
		if (client.level.getBlockState(support).isAir()) return;
		Vec3 hit = Vec3.atCenterOf(support).add(0, 0.5, 0);
		client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, support, false));
		client.player.swing(InteractionHand.MAIN_HAND);
	}
}
