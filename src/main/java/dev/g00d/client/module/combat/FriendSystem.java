package dev.g00d.client.module.combat;

import dev.g00d.client.G00DClient;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ColorSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

public final class FriendSystem extends Module {
	private final BooleanSetting protect = addSetting(new BooleanSetting("Protect", "Skip attacking friends in auras via TargetSelector", true));
	private final BooleanSetting addLook = addSetting(new BooleanSetting("Look Add", "Add looked-at player as friend when use key tapped", false));
	private final ColorSetting color = addSetting(new ColorSetting("Color", "Friend highlight color", ARGB.color(255, 80, 200, 255)));
	private boolean wasUse;

	public FriendSystem() {
		super("Friend System", "Manage friend list integration", Category.COMBAT, UiCategory.PVP_GOD);
	}

	@Override
	public void onTick(Minecraft client) {
		if (G00DClient.get() == null) return;
		G00DClient.get().friends().setHighlightColor(color.getArgb());
		if (!addLook.get() || client.player == null) return;
		boolean use = client.options.keyUse.isDown();
		if (use && !wasUse && client.crosshairPickEntity instanceof Player player) {
			if (G00DClient.get().friends().isFriend(player)) {
				G00DClient.get().friends().remove(player.getGameProfile().name());
			} else {
				G00DClient.get().friends().add(player.getGameProfile().name());
			}
		}
		wasUse = use;
	}
}
