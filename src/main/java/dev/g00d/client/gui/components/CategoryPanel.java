package dev.g00d.client.gui.components;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.Animation;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public final class CategoryPanel {
	private final UiCategory category;
	private final List<ModuleCard> cards = new ArrayList<>();
	private final Animation expandAnim = new Animation(0.0f, 11.0f);
	private final Animation hoverAnim = new Animation(0.0f, 14.0f);
	private boolean expanded;
	private int x;
	private int y;
	private int width;
	private final int headerHeight = 42;

	public CategoryPanel(UiCategory category) {
		this.category = category;
		for (Module module : G00DClient.get().modules().getByUiCategory(category)) {
			cards.add(new ModuleCard(module));
		}
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public void tick() {
		expandAnim.setTarget(expanded ? 1.0f : 0.0f);
		expandAnim.update(1.0f);
		hoverAnim.update(1.0f);
		for (ModuleCard card : cards) {
			card.tick();
		}
	}

	public int getHeight() {
		return headerHeight + (int) (contentHeight() * expandAnim.get());
	}

	private int contentHeight() {
		if (cards.isEmpty()) {
			return 28;
		}
		int rows = (cards.size() + 1) / 2;
		int total = 10;
		int index = 0;
		for (int row = 0; row < rows; row++) {
			int left = index < cards.size() ? cards.get(index++).getHeight() : 0;
			int right = index < cards.size() ? cards.get(index++).getHeight() : 0;
			total += Math.max(left, right) + 8;
		}
		return total;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + headerHeight;
		hoverAnim.setTarget(hovered ? 1.0f : 0.0f);
		int headerFill = ColorUtil.lerp(hoverAnim.get(),
			ColorUtil.withAlpha(Theme.NAVY, 170),
			ColorUtil.withAlpha(Theme.PRIMARY, 120));
		GlassRenderer.frostedPanel(graphics, x, y, width, getHeight(), 12, headerFill, Theme.BORDER);

		graphics.drawString(font, category.getIcon() + "  " + category.getDisplayName(), x + 14, y + 10, Theme.WHITE, false);
		graphics.drawString(font, category.getDescription(), x + 14, y + 24, Theme.TEXT_DIM, false);
		graphics.drawString(font, expanded ? "▼" : "▶", x + width - 20, y + 14, Theme.CYAN, false);

		if (expandAnim.get() > 0.01f) {
			GlassRenderer.enableScissor(graphics, x + 4, y + headerHeight, width - 8, getHeight() - headerHeight);
			if (cards.isEmpty()) {
				graphics.drawString(font, "No modules registered yet", x + 16, y + headerHeight + 8, Theme.TEXT_DIM, false);
			} else {
				int gap = 8;
				int cardW = (width - 24 - gap) / 2;
				int cx = x + 12;
				int cy = y + headerHeight + 8;
				int col = 0;
				int rowHeight = 0;
				for (ModuleCard card : cards) {
					card.setBounds(cx + col * (cardW + gap), cy, cardW);
					card.render(graphics, font, mouseX, mouseY);
					rowHeight = Math.max(rowHeight, card.getHeight());
					col++;
					if (col == 2) {
						col = 0;
						cy += rowHeight + gap;
						rowHeight = 0;
					}
				}
			}
			GlassRenderer.disableScissor(graphics);
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + headerHeight) {
			expanded = !expanded;
			return true;
		}
		if (expandAnim.get() > 0.5f) {
			for (ModuleCard card : cards) {
				if (card.mouseClicked(mouseX, mouseY, button)) {
					return true;
				}
			}
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button) {
		for (ModuleCard card : cards) {
			card.mouseDragged(mouseX, mouseY, button);
		}
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		for (ModuleCard card : cards) {
			card.mouseReleased(mouseX, mouseY, button);
		}
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		for (ModuleCard card : cards) {
			if (card.keyPressed(keyCode, scanCode, modifiers)) {
				return true;
			}
		}
		return false;
	}
}
