package dev.g00d.client.module.bridging;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class PlacementPreview extends Module {
	private String preview = "-";

	public PlacementPreview() {
		super("Placement Preview", "Show next placement position", Category.BRIDGING, UiCategory.SUPER_BRIDGING);
	
		enableHudRender();
}

	@Override
	public void onTick(Minecraft client) {
		if (client.player == null) return;
		if (client.hitResult instanceof BlockHitResult bhr && client.hitResult.getType() == HitResult.Type.BLOCK) {
			BlockPos pos = bhr.getBlockPos().relative(bhr.getDirection());
			preview = pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
		} else {
			preview = "-";
		}
	}

	@Override
	public void onHudRender(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		GlassRenderer.hudPanel(graphics, 8, 440, 160, 18, Theme.PANEL_BG, Theme.BORDER);
		graphics.drawString(client.font, "Place: " + preview, 14, 445, Theme.TEXT, false);
	}
}
