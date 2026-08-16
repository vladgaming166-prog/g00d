package dev.g00d.client.gui.render;

import net.minecraft.util.Mth;

public final class Animation {
	private float value;
	private float target;
	private float speed;

	public Animation(float initial, float speed) {
		this.value = initial;
		this.target = initial;
		this.speed = Math.max(0.01f, speed);
	}

	public void setTarget(float target) {
		this.target = target;
	}

	public void setSpeed(float speed) {
		this.speed = Math.max(0.01f, speed);
	}

	public void setImmediate(float value) {
		this.value = value;
		this.target = value;
	}

	public float get() {
		return value;
	}

	public float getTarget() {
		return target;
	}

	public float update(float delta) {
		float factor = 1.0f - (float) Math.exp(-speed * Math.max(delta, 0.001f));
		value = Mth.lerp(factor, value, target);
		if (Math.abs(value - target) < 0.001f) {
			value = target;
		}
		return value;
	}

	public boolean isDone() {
		return Math.abs(value - target) < 0.001f;
	}
}
