package dev.g00d.client.module.combat;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class CrystalPlacementHelper extends Module {
	private final BooleanSetting autoPlace = addSetting(new BooleanSetting("Auto Place", "Place when looking at valid base", true));

	public CrystalPlacementHelper() {
		super("Crystal Placement Helper", "Assists crystal placement on obsidian/bedrock", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (!autoPlace.get() || client.player == null || client.gameMode == null || client.level == null) return;
		if (!client.player.getMainHandItem().is(Items.END_CRYSTAL)) return;
		if (!(client.hitResult instanceof BlockHitResult bhr) || client.hitResult.getType() != HitResult.Type.BLOCK) return;
		var state = client.level.getBlockState(bhr.getBlockPos());
		if (!(state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK))) return;
		if (!client.options.keyUse.isDown()) return;
		client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, bhr);
		client.player.swing(InteractionHand.MAIN_HAND);
	}
}
