package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class FastBreak extends Module {
	private final NumberSetting multiplier = addSetting(new NumberSetting("Speed", "Continue break ticks boost", 1.0, 1.0, 4.0, 0.5));

	public FastBreak() {
		super("FastBreak", "Assist block breaking speed", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (!client.options.keyAttack.isDown()) return;
		if (!(client.hitResult instanceof BlockHitResult bhr) || client.hitResult.getType() != HitResult.Type.BLOCK) return;
		BlockPos pos = bhr.getBlockPos();
		for (int i = 1; i < multiplier.getInt(); i++) {
			client.gameMode.continueDestroyBlock(pos, bhr.getDirection());
		}
	}
}
