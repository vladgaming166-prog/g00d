package dev.g00d.client.event.events;

import dev.g00d.client.event.Event;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public final class RenderHudEvent extends Event {
	private final GuiGraphics graphics;
	private final DeltaTracker delta;

	public RenderHudEvent(GuiGraphics graphics, DeltaTracker delta) {
		this.graphics = graphics;
		this.delta = delta;
	}

	public GuiGraphics graphics() {
		return graphics;
	}

	public DeltaTracker delta() {
		return delta;
	}
}
