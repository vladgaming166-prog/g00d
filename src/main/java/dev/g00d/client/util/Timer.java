package dev.g00d.client.util;

public final class Timer {
	private long start;

	public Timer() {
		reset();
	}

	public void reset() {
		start = System.currentTimeMillis();
	}

	public long elapsed() {
		return System.currentTimeMillis() - start;
	}

	public boolean hasElapsed(long ms) {
		return elapsed() >= ms;
	}

	public boolean delay(long ms) {
		if (hasElapsed(ms)) {
			reset();
			return true;
		}
		return false;
	}
}
