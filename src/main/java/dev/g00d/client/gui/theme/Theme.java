package dev.g00d.client.gui.theme;

import com.google.gson.JsonObject;
import net.minecraft.util.ARGB;

public final class Theme {
	public enum GlassBlur {
		OFF,
		LOW,
		MEDIUM,
		HIGH
	}

	/** Deep navy backdrop — not bright blue. */
	public static int PRIMARY = ARGB.color(255, 47, 128, 237);
	public static int NAVY = ARGB.color(255, 8, 14, 28);
	public static int WHITE = ARGB.color(255, 246, 250, 255);
	public static int CYAN = ARGB.color(255, 64, 210, 230);
	public static int PANEL_BG = ARGB.color(200, 12, 20, 40);
	public static int PANEL_BG_SOLID = ARGB.color(220, 14, 22, 42);
	public static int BORDER = ARGB.color(140, 90, 150, 210);
	public static int TEXT = ARGB.color(255, 236, 242, 255);
	public static int TEXT_DIM = ARGB.color(200, 150, 168, 198);
	public static int ACCENT = ARGB.color(255, 56, 190, 230);
	public static int SHADOW = ARGB.color(70, 0, 0, 0);
	public static int CARD_BG = ARGB.color(180, 14, 22, 42);
	public static int CARD_BG_ON = ARGB.color(160, 28, 64, 120);

	public static float guiScale = 1.0f;
	/** Default ON — prioritize FPS; glass still looks premium via translucent panels. */
	public static boolean performanceMode = true;
	public static GlassBlur glassBlur = GlassBlur.LOW;

	private Theme() {
	}

	public static void reset() {
		PRIMARY = ARGB.color(255, 47, 128, 237);
		NAVY = ARGB.color(255, 8, 14, 28);
		WHITE = ARGB.color(255, 246, 250, 255);
		CYAN = ARGB.color(255, 64, 210, 230);
		PANEL_BG = ARGB.color(200, 12, 20, 40);
		PANEL_BG_SOLID = ARGB.color(220, 14, 22, 42);
		BORDER = ARGB.color(140, 90, 150, 210);
		TEXT = ARGB.color(255, 236, 242, 255);
		TEXT_DIM = ARGB.color(200, 150, 168, 198);
		ACCENT = ARGB.color(255, 56, 190, 230);
		SHADOW = ARGB.color(70, 0, 0, 0);
		CARD_BG = ARGB.color(180, 14, 22, 42);
		CARD_BG_ON = ARGB.color(160, 28, 64, 120);
		guiScale = 1.0f;
		performanceMode = true;
		glassBlur = GlassBlur.LOW;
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
		if (json.has("performanceMode")) {
			performanceMode = json.get("performanceMode").getAsBoolean();
		}
		if (json.has("glassBlur")) {
			try {
				glassBlur = GlassBlur.valueOf(json.get("glassBlur").getAsString());
			} catch (IllegalArgumentException ignored) {
				glassBlur = GlassBlur.LOW;
			}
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
		json.addProperty("performanceMode", performanceMode);
		json.addProperty("glassBlur", glassBlur.name());
		return json;
	}

	private static int get(JsonObject json, String key, int fallback) {
		return json.has(key) ? json.get(key).getAsInt() : fallback;
	}
}
