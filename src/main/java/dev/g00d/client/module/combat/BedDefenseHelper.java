package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class BedDefenseHelper extends Module {
	private final BooleanSetting alert = addSetting(new BooleanSetting("Alert", "Notify when looking at a bed", true));
	private boolean lastAlert;

	public BedDefenseHelper() {
		super("Bed Defense Helper", "Highlights bed interaction for defense", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null) return;
		boolean looking = client.hitResult instanceof BlockHitResult bhr
			&& client.hitResult.getType() == HitResult.Type.BLOCK
			&& client.level.getBlockState(bhr.getBlockPos()).getBlock() instanceof BedBlock;
		if (looking && alert.get() && !lastAlert && dev.g00d.client.G00DClient.get() != null) {
			dev.g00d.client.G00DClient.get().notifications().push("Bed in crosshair",
				dev.g00d.client.notify.NotificationManager.Type.INFO);
		}
		lastAlert = looking;
	}
}
