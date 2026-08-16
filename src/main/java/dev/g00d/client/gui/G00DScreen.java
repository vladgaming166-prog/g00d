package dev.g00d.client.gui;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.components.CategoryPanel;
import dev.g00d.client.gui.render.Animation;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.gui.views.ConfigView;
import dev.g00d.client.gui.views.HudEditorView;
import dev.g00d.client.gui.views.SettingsView;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class G00DScreen extends Screen {
	public enum View {
		MODULES,
		SETTINGS,
		CONFIG,
		HUD
	}

	private final List<CategoryPanel> categories = new ArrayList<>();
	private final Animation openAnim = new Animation(0.0f, 12.0f);
	private final SettingsView settingsView = new SettingsView();
	private final ConfigView configView = new ConfigView();
	private final HudEditorView hudEditorView = new HudEditorView();

	private View view = View.MODULES;
	private float scroll;
	private float targetScroll;
	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;

	public G00DScreen() {
		super(Component.literal("G00D Client"));
		for (UiCategory category : UiCategory.values()) {
			categories.add(new CategoryPanel(category));
		}
		openAnim.setTarget(1.0f);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		layout();
	}

	@Override
	public void tick() {
		openAnim.update(1.0f);
		scroll = Mth.lerp(0.4f, scroll, targetScroll);
		if (view == View.MODULES) {
			for (CategoryPanel panel : categories) {
				panel.tick();
			}
		} else if (view == View.SETTINGS) {
			settingsView.tick();
		} else if (view == View.CONFIG) {
			configView.tick();
		} else {
			hudEditorView.tick();
		}
	}

	private void layout() {
		float scale = Theme.guiScale;
		panelW = Mth.clamp((int) (width * 0.58f * scale), 440, 700);
		panelH = Mth.clamp((int) (height * 0.70f * scale), 340, 540);
		panelX = (width - panelW) / 2;
		panelY = (height - panelH) / 2;

		float cfgX = G00DClient.get().config().getGuiX();
		float cfgY = G00DClient.get().config().getGuiY();
		if (cfgX >= 0 && cfgY >= 0) {
			panelX = Mth.clamp((int) cfgX, 8, Math.max(8, width - panelW - 8));
			panelY = Mth.clamp((int) cfgY, 8, Math.max(8, height - panelH - 8));
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		float open = openAnim.get();
		graphics.fill(0, 0, width, height, ARGB.color((int) (160 * open), 6, 10, 22));

		int drawY = panelY + (int) ((1.0f - open) * 16.0f);
		GlassRenderer.frostedPanel(graphics, panelX, drawY, panelW, panelH, 12, Theme.PANEL_BG, Theme.BORDER);
		// Brand accent line
		graphics.fill(panelX + 18, drawY + 46, panelX + panelW - 18, drawY + 47, Theme.ACCENT);

		graphics.drawString(this.font, "G00D CLIENT", panelX + 22, drawY + 16, Theme.WHITE, false);
		graphics.drawString(this.font, "PvP · Bridging · HUD", panelX + 22, drawY + 30, Theme.TEXT_DIM, false);

		renderBottomButtons(graphics, mouseX, mouseY, drawY);

		int contentTop = drawY + 54;
		int contentH = panelH - 100;
		GlassRenderer.enableScissor(graphics, panelX + 12, contentTop, panelW - 24, contentH);
		int contentY = contentTop - (int) scroll;
		int clipTop = contentTop;
		int clipBottom = contentTop + contentH;

		switch (view) {
			case MODULES -> renderModules(graphics, mouseX, mouseY, contentY, clipTop, clipBottom);
			case SETTINGS -> settingsView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
			case CONFIG -> configView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
			case HUD -> hudEditorView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
		}
		GlassRenderer.disableScissor(graphics);

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	private void renderModules(GuiGraphics graphics, int mouseX, int mouseY, int contentY, int clipTop, int clipBottom) {
		int y = contentY;
		for (CategoryPanel panel : categories) {
			panel.setBounds(panelX + 18, y, panelW - 36);
			panel.setClip(clipTop, clipBottom);
			panel.render(graphics, this.font, mouseX, mouseY);
			y += panel.getHeight() + 10;
		}
		int maxScroll = Math.max(0, y - contentY - (panelH - 110));
		targetScroll = Mth.clamp(targetScroll, 0, maxScroll);
	}

	private void renderBottomButtons(GuiGraphics graphics, int mouseX, int mouseY, int drawY) {
		String[] labels = {"Modules", "Settings", "Config", "HUD"};
		View[] views = {View.MODULES, View.SETTINGS, View.CONFIG, View.HUD};
		int buttonW = 78;
		int buttonH = 22;
		int total = labels.length * buttonW + (labels.length - 1) * 8;
		int startX = panelX + (panelW - total) / 2;
		int by = drawY + panelH - 34;
		for (int i = 0; i < labels.length; i++) {
			int bx = startX + i * (buttonW + 8);
			boolean hovered = mouseX >= bx && mouseX <= bx + buttonW && mouseY >= by && mouseY <= by + buttonH;
			boolean active = view == views[i];
			int fill = active ? Theme.CARD_BG_ON : (hovered ? ARGB.color(200, 18, 28, 48) : Theme.CARD_BG);
			GlassRenderer.panel(graphics, bx, by, buttonW, buttonH, fill, active ? Theme.CYAN : Theme.BORDER);
			int textX = bx + (buttonW - this.font.width(labels[i])) / 2;
			graphics.drawString(this.font, labels[i], textX, by + 7, Theme.TEXT, false);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		double mouseX = event.x();
		double mouseY = event.y();
		int button = event.button();
		if (button != 0) {
			return super.mouseClicked(event, doubled);
		}

		int drawY = panelY;
		int buttonW = 78;
		int buttonH = 22;
		int by = drawY + panelH - 34;
		String[] labels = {"Modules", "Settings", "Config", "HUD"};
		View[] views = {View.MODULES, View.SETTINGS, View.CONFIG, View.HUD};
		int total = labels.length * buttonW + (labels.length - 1) * 8;
		int startX = panelX + (panelW - total) / 2;
		for (int i = 0; i < labels.length; i++) {
			int bx = startX + i * (buttonW + 8);
			if (mouseX >= bx && mouseX <= bx + buttonW && mouseY >= by && mouseY <= by + buttonH) {
				view = views[i];
				return true;
			}
		}

		int contentY = drawY + 54 - (int) scroll;
		boolean consumed = switch (view) {
			case MODULES -> {
				boolean hit = false;
				int y = contentY;
				for (CategoryPanel panel : categories) {
					panel.setBounds(panelX + 18, y, panelW - 36);
					if (panel.mouseClicked(mouseX, mouseY, button)) {
						hit = true;
						break;
					}
					y += panel.getHeight() + 10;
				}
				yield hit;
			}
			case SETTINGS -> settingsView.mouseClicked(mouseX, mouseY, button);
			case CONFIG -> configView.mouseClicked(mouseX, mouseY, button);
			case HUD -> hudEditorView.mouseClicked(mouseX, mouseY, button);
		};
		return consumed || super.mouseClicked(event, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (view == View.HUD) {
			hudEditorView.mouseReleased(event.x(), event.y(), event.button());
		}
		for (CategoryPanel panel : categories) {
			panel.mouseReleased(event.x(), event.y(), event.button());
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (view == View.HUD) {
			hudEditorView.mouseDragged(event.x(), event.y(), event.button(), dragX, dragY);
		}
		for (CategoryPanel panel : categories) {
			panel.mouseDragged(event.x(), event.y(), event.button());
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		targetScroll -= (float) (scrollY * 22.0);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
			onClose();
			return true;
		}
		for (CategoryPanel panel : categories) {
			if (panel.keyPressed(event.key(), event.scancode(), event.modifiers())) {
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		G00DClient.get().config().setGuiPos(panelX, panelY);
		G00DClient.get().config().setGuiScale(Theme.guiScale);
		G00DClient.get().config().saveQuiet();
		super.onClose();
	}

	public View getView() {
		return view;
	}

	public boolean isHudEditorOpen() {
		return view == View.HUD;
	}
}
