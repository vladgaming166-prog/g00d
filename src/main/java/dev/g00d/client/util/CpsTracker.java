package dev.g00d.client.util;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
	private static final CpsTracker INSTANCE = new CpsTracker();

	private final Deque<Long> leftClicks = new ArrayDeque<>();
	private final Deque<Long> rightClicks = new ArrayDeque<>();

	private CpsTracker() {
	}

	public static CpsTracker get() {
		return INSTANCE;
	}

	public void registerLeftClick() {
		leftClicks.addLast(System.currentTimeMillis());
		prune(leftClicks);
	}

	public void registerRightClick() {
		rightClicks.addLast(System.currentTimeMillis());
		prune(rightClicks);
	}

	public int getLeftCps() {
		prune(leftClicks);
		return leftClicks.size();
	}

	public int getRightCps() {
		prune(rightClicks);
		return rightClicks.size();
	}

	private static void prune(Deque<Long> clicks) {
		long cutoff = System.currentTimeMillis() - 1000L;
		while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
			clicks.removeFirst();
		}
	}
}
