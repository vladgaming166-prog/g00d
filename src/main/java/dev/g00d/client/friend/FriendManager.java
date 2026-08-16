package dev.g00d.client.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.g00d.client.G00DClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class FriendManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path file;
	private final Set<String> friends = new LinkedHashSet<>();
	private int highlightColor = ARGB.color(255, 80, 200, 255);

	public FriendManager() {
		this.file = FabricLoader.getInstance().getConfigDir().resolve("g00d-client").resolve("friends.json");
		load();
	}

	public void add(String name) {
		if (name == null || name.isBlank()) {
			return;
		}
		friends.add(normalize(name));
		save();
	}

	public void remove(String name) {
		if (name == null) {
			return;
		}
		friends.remove(normalize(name));
		save();
	}

	public boolean isFriend(String name) {
		return name != null && friends.contains(normalize(name));
	}

	public boolean isFriend(Player player) {
		return player != null && isFriend(player.getGameProfile().name());
	}

	public List<String> search(String query) {
		if (query == null || query.isBlank()) {
			return getAll();
		}
		String needle = normalize(query);
		List<String> matches = new ArrayList<>();
		for (String friend : friends) {
			if (friend.contains(needle)) {
				matches.add(friend);
			}
		}
		return matches;
	}

	public List<String> getAll() {
		return Collections.unmodifiableList(new ArrayList<>(friends));
	}

	public int getHighlightColor() {
		return highlightColor;
	}

	public void setHighlightColor(int highlightColor) {
		this.highlightColor = highlightColor;
		save();
	}

	public void load() {
		try {
			Files.createDirectories(file.getParent());
			if (!Files.exists(file)) {
				save();
				return;
			}
			try (Reader reader = Files.newBufferedReader(file)) {
				JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
				friends.clear();
				if (root.has("friends")) {
					JsonArray array = root.getAsJsonArray("friends");
					array.forEach(el -> friends.add(normalize(el.getAsString())));
				}
				if (root.has("highlightColor")) {
					highlightColor = root.get("highlightColor").getAsInt();
				}
			}
		} catch (Exception e) {
			G00DClient.LOGGER.error("Failed to load friends", e);
		}
	}

	public void save() {
		try {
			Files.createDirectories(file.getParent());
			JsonObject root = new JsonObject();
			JsonArray array = new JsonArray();
			for (String friend : friends) {
				array.add(friend);
			}
			root.add("friends", array);
			root.addProperty("highlightColor", highlightColor);
			try (Writer writer = Files.newBufferedWriter(file)) {
				GSON.toJson(root, writer);
			}
		} catch (Exception e) {
			G00DClient.LOGGER.error("Failed to save friends", e);
		}
	}

	private static String normalize(String name) {
		return name.trim().toLowerCase(Locale.ROOT);
	}
}
