package dev.g00d.client.gui.theme;

import com.google.gson.JsonObject;
import net.minecraft.util.ARGB;

public final class Theme {
	public static int PRIMARY = ARGB.color(255, 56, 132, 255);
	public static int NAVY = ARGB.color(255, 10, 22, 48);
	public static int WHITE = ARGB.color(255, 245, 250, 255);
	public static int CYAN = ARGB.color(255, 72, 220, 255);
	public static int PANEL_BG = ARGB.color(210, 16, 28, 58);
	public static int BORDER = ARGB.color(180, 120, 190, 255);
	public static int TEXT = ARGB.color(255, 236, 244, 255);
	public static int TEXT_DIM = ARGB.color(220, 160, 185, 220);
	public static int ACCENT = ARGB.color(255, 64, 210, 255);
	public static int SHADOW = ARGB.color(90, 0, 0, 0);
	public static float guiScale = 1.0f;

	private Theme() {
	}

	public static void reset() {
		PRIMARY = ARGB.color(255, 56, 132, 255);
		NAVY = ARGB.color(255, 10, 22, 48);
		WHITE = ARGB.color(255, 245, 250, 255);
		CYAN = ARGB.color(255, 72, 220, 255);
		PANEL_BG = ARGB.color(210, 16, 28, 58);
		BORDER = ARGB.color(180, 120, 190, 255);
		TEXT = ARGB.color(255, 236, 244, 255);
		TEXT_DIM = ARGB.color(220, 160, 185, 220);
		ACCENT = ARGB.color(255, 64, 210, 255);
		SHADOW = ARGB.color(90, 0, 0, 0);
		guiScale = 1.0f;
	}

	public static void load(JsonObject json) {
		if (json == null) {
			return;
		}
		PRIMARY = get(json, "primary", PRIMARY);
		NAVY = get(json, "navy", NAVY);
		WHITE = get(json, "white", WHITE);
		CYAN = get(json, "cyan", CYAN);
		PANEL_BG = get(json, "panelBg", PANEL_BG);
		BORDER = get(json, "border", BORDER);
		TEXT = get(json, "text", TEXT);
		TEXT_DIM = get(json, "textDim", TEXT_DIM);
		ACCENT = get(json, "accent", ACCENT);
		SHADOW = get(json, "shadow", SHADOW);
		if (json.has("guiScale")) {
			guiScale = json.get("guiScale").getAsFloat();
		}
	}

	public static JsonObject save() {
		JsonObject json = new JsonObject();
		json.addProperty("primary", PRIMARY);
		json.addProperty("navy", NAVY);
		json.addProperty("white", WHITE);
		json.addProperty("cyan", CYAN);
		json.addProperty("panelBg", PANEL_BG);
		json.addProperty("border", BORDER);
		json.addProperty("text", TEXT);
		json.addProperty("textDim", TEXT_DIM);
		json.addProperty("accent", ACCENT);
		json.addProperty("shadow", SHADOW);
		json.addProperty("guiScale", guiScale);
		return json;
	}

	private static int get(JsonObject json, String key, int fallback) {
		return json.has(key) ? json.get(key).getAsInt() : fallback;
	}
}
