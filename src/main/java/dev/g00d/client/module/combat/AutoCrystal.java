package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.target.TargetSelector;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoCrystal extends Module {
	private final NumberSetting range = addSetting(new NumberSetting("Range", "Crystal range", 5.0, 1.0, 6.0, 0.1));
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Action delay ms", 40.0, 0.0, 400.0, 5.0));
	private final BooleanSetting place = addSetting(new BooleanSetting("Place", "Place crystals when looking at obsidian", true));
	private final BooleanSetting breakCrystal = addSetting(new BooleanSetting("Break", "Break nearby crystals", true));
	private final Timer timer = new Timer();
	private final TargetSelector selector = new TargetSelector();

	public AutoCrystal() {
		super("Auto Crystal", "Simple place/break crystal helper", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.level == null || client.gameMode == null) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		selector.range(range.getValue()).players(true).mobs(false).animals(false).friends(false);
		if (selector.findTarget(client.player, client.level).isEmpty()) return;

		if (breakCrystal.get()) {
			AABB box = client.player.getBoundingBox().inflate(range.getValue());
			EndCrystal nearest = null;
			double best = Double.MAX_VALUE;
			for (EndCrystal crystal : client.level.getEntitiesOfClass(EndCrystal.class, box)) {
				double d = client.player.distanceTo(crystal);
				if (d < best) {
					best = d;
					nearest = crystal;
				}
			}
			if (nearest != null) {
				client.gameMode.attack(client.player, nearest);
				client.player.swing(InteractionHand.MAIN_HAND);
				timer.reset();
				return;
			}
		}

		if (place.get() && client.player.getMainHandItem().is(Items.END_CRYSTAL)
			&& client.hitResult instanceof BlockHitResult bhr
			&& client.hitResult.getType() == HitResult.Type.BLOCK) {
			var state = client.level.getBlockState(bhr.getBlockPos());
			if (state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK)) {
				client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, bhr);
				client.player.swing(InteractionHand.MAIN_HAND);
				timer.reset();
			}
		}
	}
}
