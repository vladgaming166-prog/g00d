package dev.g00d.client.event.events;

import dev.g00d.client.event.Event;
import net.minecraft.client.Minecraft;

public final class TickEvent extends Event {
	private final Minecraft client;

	public TickEvent(Minecraft client) {
		this.client = client;
	}

	public Minecraft client() {
		return client;
	}
}
