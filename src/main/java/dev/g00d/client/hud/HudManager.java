package dev.g00d.client.hud;

import dev.g00d.client.G00DClient;
import dev.g00d.client.event.events.RenderHudEvent;
import dev.g00d.client.gui.G00DScreen;
import dev.g00d.client.hud.elements.ActiveModulesHud;
import dev.g00d.client.hud.elements.ArmorHud;
import dev.g00d.client.hud.elements.BridgingHud;
import dev.g00d.client.hud.elements.CoordinatesHud;
import dev.g00d.client.hud.elements.CpsHud;
import dev.g00d.client.hud.elements.FpsHud;
import dev.g00d.client.hud.elements.KeystrokesHud;
import dev.g00d.client.hud.elements.PingHud;
import dev.g00d.client.hud.elements.PotionHud;
import dev.g00d.client.hud.elements.TargetHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HudManager {
	private final List<HudElement> elements = new ArrayList<>();
	private boolean editorOpen;

	public void register() {
		elements.clear();
		elements.add(new FpsHud());
		elements.add(new CpsHud());
		elements.add(new PingHud());
		elements.add(new CoordinatesHud());
		elements.add(new KeystrokesHud());
		elements.add(new TargetHud());
		elements.add(new ArmorHud());
		elements.add(new PotionHud());
		elements.add(new ActiveModulesHud());
		elements.add(new BridgingHud());
	}

	public List<HudElement> getElements() {
		return Collections.unmodifiableList(elements);
	}

	public HudElement findByName(String name) {
		if (name == null) {
			return null;
		}
		for (HudElement element : elements) {
			if (element.getName().equalsIgnoreCase(name)) {
				return element;
			}
		}
		return null;
	}

	public void setEditorOpen(boolean editorOpen) {
		this.editorOpen = editorOpen;
	}

	public boolean isEditorOpen() {
		Minecraft client = Minecraft.getInstance();
		return editorOpen || (client.screen instanceof G00DScreen screen && screen.isHudEditorOpen());
	}

	public void onTick(Minecraft client) {
		if (!(client.screen instanceof G00DScreen screen) || !screen.isHudEditorOpen()) {
			editorOpen = false;
		}
	}

	public void render(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.options.hideGui) {
			return;
		}
		for (HudElement element : elements) {
			if (!element.isVisible()) {
				continue;
			}
			element.render(graphics, client, delta);
		}
		G00DClient.get().events().post(new RenderHudEvent(graphics, delta));
		for (var module : G00DClient.get().modules().getEnabled()) {
			module.onHudRender(graphics, delta);
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!isEditorOpen()) {
			return false;
		}
		for (int i = elements.size() - 1; i >= 0; i--) {
			if (elements.get(i).mouseClicked(mouseX, mouseY, button)) {
				return true;
			}
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button) {
		if (!isEditorOpen()) {
			return;
		}
		for (HudElement element : elements) {
			element.mouseDragged(mouseX, mouseY, button);
		}
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		for (HudElement element : elements) {
			element.mouseReleased(mouseX, mouseY, button);
		}
	}
}
