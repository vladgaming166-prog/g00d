package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class FastPlace extends Module {
	private final NumberSetting delay = addSetting(new NumberSetting("Delay", "Place delay ms", 0.0, 0.0, 200.0, 5.0));
	private final Timer timer = new Timer();

	public FastPlace() {
		super("FastPlace", "Reduce right-click delay for placing", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null || client.gameMode == null) return;
		if (!client.options.keyUse.isDown()) return;
		if (!(client.player.getMainHandItem().getItem() instanceof BlockItem)
			&& !(client.player.getOffhandItem().getItem() instanceof BlockItem)) return;
		if (!(client.hitResult instanceof BlockHitResult bhr) || client.hitResult.getType() != HitResult.Type.BLOCK) return;
		if (!timer.hasElapsed(delay.getLong())) return;
		InteractionHand hand = client.player.getMainHandItem().getItem() instanceof BlockItem
			? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		client.gameMode.useItemOn(client.player, hand, bhr);
		client.player.swing(hand);
		timer.reset();
	}
}
