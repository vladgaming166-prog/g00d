package dev.g00d.client.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class EventBus {
	private final Map<Class<? extends Event>, List<Consumer<? extends Event>>> listeners = new ConcurrentHashMap<>();

	@SuppressWarnings("unchecked")
	public <T extends Event> void subscribe(Class<T> type, Consumer<T> listener) {
		listeners.computeIfAbsent(type, k -> new ArrayList<>()).add(listener);
	}

	public <T extends Event> void unsubscribe(Class<T> type, Consumer<T> listener) {
		List<Consumer<? extends Event>> list = listeners.get(type);
		if (list != null) {
			list.remove(listener);
		}
	}

	@SuppressWarnings("unchecked")
	public <T extends Event> void post(T event) {
		List<Consumer<? extends Event>> list = listeners.get(event.getClass());
		if (list == null) {
			return;
		}
		for (Consumer<? extends Event> listener : List.copyOf(list)) {
			((Consumer<T>) listener).accept(event);
			if (event.isCancelled()) {
				break;
			}
		}
	}
}
