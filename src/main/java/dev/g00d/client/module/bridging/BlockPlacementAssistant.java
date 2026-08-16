package dev.g00d.client.module.bridging;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class BlockPlacementAssistant extends Module {
	private final BooleanSetting requireLook = addSetting(new BooleanSetting("Require Look", "Only place on looked block", true));

	public BlockPlacementAssistant() {
		super("Block Placement Assistant", "Helps place blocks under crosshair", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)) return;
		if (!client.options.keyUse.isDown()) return;
		if (requireLook.get() && (!(client.hitResult instanceof BlockHitResult) || client.hitResult.getType() != HitResult.Type.BLOCK)) return;
		if (client.hitResult instanceof BlockHitResult bhr) {
			client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, bhr);
			client.player.swing(InteractionHand.MAIN_HAND);
		}
	}
}
