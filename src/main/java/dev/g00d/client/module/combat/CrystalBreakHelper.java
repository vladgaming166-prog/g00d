package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class CrystalBreakHelper extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Break delay ms", 20.0, 0.0, 200.0, 5.0));
	private long lastBreak;

	public CrystalBreakHelper() {
		super("Crystal Break Helper", "Break crystal under crosshair", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (System.currentTimeMillis() - lastBreak < delay.getLong()) return;
		if (client.hitResult != null && client.hitResult.getType() == HitResult.Type.ENTITY
			&& client.hitResult instanceof EntityHitResult ehr
			&& ehr.getEntity() instanceof EndCrystal) {
			client.gameMode.attack(client.player, ehr.getEntity());
			client.player.swing(InteractionHand.MAIN_HAND);
			lastBreak = System.currentTimeMillis();
		}
	}
}
