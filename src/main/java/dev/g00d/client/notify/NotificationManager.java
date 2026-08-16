package dev.g00d.client.notify;

import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class NotificationManager {
	public enum Type {
		SUCCESS(0xFF3DDC97),
		INFO(0xFF4C9AFF),
		WARNING(0xFFFFC857),
		ERROR(0xFFFF5C7A);

		private final int accent;

		Type(int accent) {
			this.accent = accent;
		}

		public int getAccent() {
			return accent;
		}
	}

	private final List<Entry> queue = new ArrayList<>();

	public void push(String message, Type type) {
		queue.add(new Entry(message, type, System.currentTimeMillis()));
		if (queue.size() > 8) {
			queue.remove(0);
		}
	}

	public void onTick() {
		long now = System.currentTimeMillis();
		queue.removeIf(entry -> now - entry.created > entry.lifetime);
	}

	public void render(GuiGraphics graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null) {
			return;
		}
		int screenWidth = mc.getWindow().getGuiScaledWidth();
		int screenHeight = mc.getWindow().getGuiScaledHeight();
		int y = screenHeight - 28;
		long now = System.currentTimeMillis();

		for (int i = queue.size() - 1; i >= 0; i--) {
			Entry entry = queue.get(i);
			long age = now - entry.created;
			float fadeIn = Mth.clamp(age / 180.0f, 0.0f, 1.0f);
			float fadeOut = age > entry.lifetime - 350
				? Mth.clamp((entry.lifetime - age) / 350.0f, 0.0f, 1.0f)
				: 1.0f;
			float alpha = fadeIn * fadeOut;
			if (alpha <= 0.01f) {
				continue;
			}

			int width = Math.max(120, mc.font.width(entry.message) + 28);
			int height = 22;
			int x = screenWidth - width - 12;
			int slide = (int) ((1.0f - fadeIn) * 24.0f);

			int bg = ColorUtil.withAlpha(Theme.PANEL_BG, (int) (190 * alpha));
			int border = ColorUtil.withAlpha(Theme.BORDER, (int) (220 * alpha));
			int accent = ColorUtil.withAlpha(entry.type.getAccent(), (int) (255 * alpha));
			int text = ColorUtil.withAlpha(Theme.TEXT, (int) (255 * alpha));

			GlassRenderer.frostedPanel(graphics, x + slide, y - height, width, height, 6, bg, border);
			graphics.fill(x + slide, y - height + 4, x + slide + 3, y - 4, accent);
			graphics.drawString(mc.font, entry.message, x + slide + 10, y - height + 7, text, false);
			y -= height + 6;
		}
	}

	private static final class Entry {
		private final String message;
		private final Type type;
		private final long created;
		private final long lifetime = 3200L;

		private Entry(String message, Type type, long created) {
			this.message = message;
			this.type = type;
			this.created = created;
		}
	}
}
