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
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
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
	private final Animation openAnim = new Animation(0.0f, 10.0f);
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
		scroll = Mth.lerp(0.35f, scroll, targetScroll);
		for (CategoryPanel panel : categories) {
			panel.tick();
		}
		settingsView.tick();
		configView.tick();
		hudEditorView.tick();
	}

	private void layout() {
		float scale = Theme.guiScale;
		panelW = Mth.clamp((int) (width * 0.62f * scale), 420, 720);
		panelH = Mth.clamp((int) (height * 0.72f * scale), 320, 520);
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
		int backdrop = ColorUtil.withAlpha(Theme.NAVY, (int) (180 * open));
		graphics.fill(0, 0, width, height, backdrop);
		gradientAccent(graphics, open);

		int drawY = panelY + (int) ((1.0f - open) * 24.0f);
		GlassRenderer.frostedPanel(graphics, panelX, drawY, panelW, panelH, 14, Theme.PANEL_BG, Theme.BORDER);

		graphics.drawString(this.font, "G00D CLIENT", panelX + 22, drawY + 18, Theme.WHITE, false);
		graphics.drawString(this.font, "Liquid Glass Control Deck", panelX + 22, drawY + 34, Theme.TEXT_DIM, false);

		renderBottomButtons(graphics, mouseX, mouseY, drawY);

		GlassRenderer.enableScissor(graphics, panelX + 12, drawY + 54, panelW - 24, panelH - 100);
		int contentY = drawY + 58 - (int) scroll;
		switch (view) {
			case MODULES -> renderModules(graphics, mouseX, mouseY, contentY);
			case SETTINGS -> settingsView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
			case CONFIG -> configView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
			case HUD -> hudEditorView.render(graphics, this.font, panelX + 18, contentY, panelW - 36, mouseX, mouseY);
		}
		GlassRenderer.disableScissor(graphics);

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	private void gradientAccent(GuiGraphics graphics, float open) {
		int top = ColorUtil.withAlpha(Theme.PRIMARY, (int) (40 * open));
		int bottom = ColorUtil.withAlpha(Theme.CYAN, (int) (18 * open));
		graphics.fillGradient(0, 0, width, height / 2, top, 0x00000000);
		graphics.fillGradient(0, height / 2, width, height, 0x00000000, bottom);
	}

	private void renderModules(GuiGraphics graphics, int mouseX, int mouseY, int contentY) {
		int y = contentY;
		for (CategoryPanel panel : categories) {
			panel.setBounds(panelX + 18, y, panelW - 36);
			panel.render(graphics, this.font, mouseX, mouseY);
			y += panel.getHeight() + 10;
		}
		int maxScroll = Math.max(0, y - contentY - (panelH - 110));
		targetScroll = Mth.clamp(targetScroll, 0, maxScroll);
	}

	private void renderBottomButtons(GuiGraphics graphics, int mouseX, int mouseY, int drawY) {
		String[] labels = {"Settings", "Config", "HUD"};
		View[] views = {View.SETTINGS, View.CONFIG, View.HUD};
		int buttonW = 88;
		int buttonH = 22;
		int startX = panelX + panelW - (buttonW * 3) - 36;
		int by = drawY + panelH - 34;
		for (int i = 0; i < labels.length; i++) {
			int bx = startX + i * (buttonW + 8);
			boolean hovered = mouseX >= bx && mouseX <= bx + buttonW && mouseY >= by && mouseY <= by + buttonH;
			boolean active = view == views[i];
			int fill = active ? ColorUtil.withAlpha(Theme.CYAN, 90) : ColorUtil.withAlpha(Theme.NAVY, hovered ? 180 : 140);
			GlassRenderer.roundedRect(graphics, bx, by, buttonW, buttonH, 6, fill);
			GlassRenderer.roundedBorder(graphics, bx, by, buttonW, buttonH, 6, Theme.BORDER, 1);
			int textX = bx + (buttonW - this.font.width(labels[i])) / 2;
			graphics.drawString(this.font, labels[i], textX, by + 7, Theme.TEXT, false);
		}

		int modulesX = panelX + 18;
		boolean modulesHovered = mouseX >= modulesX && mouseX <= modulesX + 88 && mouseY >= by && mouseY <= by + buttonH;
		boolean modulesActive = view == View.MODULES;
		int fill = modulesActive ? ColorUtil.withAlpha(Theme.PRIMARY, 110) : ColorUtil.withAlpha(Theme.NAVY, modulesHovered ? 180 : 140);
		GlassRenderer.roundedRect(graphics, modulesX, by, 88, buttonH, 6, fill);
		GlassRenderer.roundedBorder(graphics, modulesX, by, 88, buttonH, 6, Theme.BORDER, 1);
		graphics.drawString(this.font, "Modules", modulesX + 20, by + 7, Theme.TEXT, false);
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
		int buttonW = 88;
		int buttonH = 22;
		int by = drawY + panelH - 34;
		int modulesX = panelX + 18;
		if (mouseX >= modulesX && mouseX <= modulesX + 88 && mouseY >= by && mouseY <= by + buttonH) {
			view = View.MODULES;
			return true;
		}
		String[] labels = {"Settings", "Config", "HUD"};
		View[] views = {View.SETTINGS, View.CONFIG, View.HUD};
		int startX = panelX + panelW - (buttonW * 3) - 36;
		for (int i = 0; i < labels.length; i++) {
			int bx = startX + i * (buttonW + 8);
			if (mouseX >= bx && mouseX <= bx + buttonW && mouseY >= by && mouseY <= by + buttonH) {
				view = views[i];
				return true;
			}
		}

		int contentY = drawY + 58 - (int) scroll;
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
		targetScroll -= (float) (scrollY * 18.0);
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
		super.onClose();
	}

	public View getView() {
		return view;
	}

	public boolean isHudEditorOpen() {
		return view == View.HUD;
	}
}
