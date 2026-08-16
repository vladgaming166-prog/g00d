package dev.g00d.client.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HudElement {
	private final String name;
	private float x;
	private float y;
	private final float defaultX;
	private final float defaultY;
	private float scale = 1.0f;
	private float opacity = 1.0f;
	private boolean visible;
	private boolean dragging;
	private double dragOffsetX;
	private double dragOffsetY;

	protected HudElement(String name, float defaultX, float defaultY, boolean defaultVisible) {
		this.name = name;
		this.defaultX = defaultX;
		this.defaultY = defaultY;
		this.x = defaultX;
		this.y = defaultY;
		this.visible = defaultVisible;
	}

	protected HudElement(String name, float defaultX, float defaultY) {
		this(name, defaultX, defaultY, false);
	}

	public String getName() {
		return name;
	}

	public float getX() {
		return x;
	}

	public float getY() {
		return y;
	}

	public void setX(float x) {
		this.x = x;
	}

	public void setY(float y) {
		this.y = y;
	}

	public float getScale() {
		return scale;
	}

	public void setScale(float scale) {
		this.scale = Math.max(0.5f, Math.min(2.5f, scale));
	}

	public float getOpacity() {
		return opacity;
	}

	public void setOpacity(float opacity) {
		this.opacity = Math.max(0.15f, Math.min(1.0f, opacity));
	}

	public boolean isVisible() {
		return visible;
	}

	public void setVisible(boolean visible) {
		this.visible = visible;
	}

	public boolean isDragging() {
		return dragging;
	}

	public void resetPosition() {
		this.x = defaultX;
		this.y = defaultY;
	}

	public abstract int getWidth();

	public abstract int getHeight();

	/** Tick/update cached data — called from client tick, not render. */
	public void tick(Minecraft client) {
	}

	public abstract void render(GuiGraphics graphics, Minecraft client, DeltaTracker delta);

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || button != 0) {
			return false;
		}
		if (contains(mouseX, mouseY)) {
			dragging = true;
			dragOffsetX = mouseX - x;
			dragOffsetY = mouseY - y;
			return true;
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button) {
		if (dragging) {
			x = (float) (mouseX - dragOffsetX);
			y = (float) (mouseY - dragOffsetY);
		}
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		dragging = false;
	}

	public boolean contains(double mouseX, double mouseY) {
		return mouseX >= x && mouseX <= x + getWidth() * scale && mouseY >= y && mouseY <= y + getHeight() * scale;
	}

	protected int applyOpacity(int argb) {
		int a = (int) (((argb >>> 24) & 0xFF) * opacity);
		return (a << 24) | (argb & 0x00FFFFFF);
	}
}
