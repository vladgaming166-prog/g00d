package dev.g00d.client.gui.components;

import dev.g00d.client.G00DClient;
import dev.g00d.client.gui.render.Animation;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public final class CategoryPanel {
	private final UiCategory category;
	private final List<ModuleCard> cards = new ArrayList<>();
	private final Animation expandAnim = new Animation(0.0f, 14.0f);
	private final Animation hoverAnim = new Animation(0.0f, 16.0f);
	private boolean expanded;
	private int x;
	private int y;
	private int width;
	private final int headerHeight = 44;
	private int clipTop;
	private int clipBottom;
	private String titleCache;
	private String descCache;

	public CategoryPanel(UiCategory category) {
		this.category = category;
		this.titleCache = category.getIcon() + "  " + category.getDisplayName();
		this.descCache = category.getDescription();
		for (Module module : G00DClient.get().modules().getByUiCategory(category)) {
			cards.add(new ModuleCard(module));
		}
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public void setClip(int clipTop, int clipBottom) {
		this.clipTop = clipTop;
		this.clipBottom = clipBottom;
	}

	public void tick() {
		expandAnim.setTarget(expanded ? 1.0f : 0.0f);
		expandAnim.update(1.0f);
		hoverAnim.update(1.0f);
		if (expandAnim.get() > 0.01f) {
			for (ModuleCard card : cards) {
				card.tick();
			}
		}
	}

	public int getHeight() {
		if (expandAnim.get() < 0.01f) {
			return headerHeight;
		}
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

	public boolean isExpanded() {
		return expanded;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		int height = getHeight();
		// Entirely outside clip? skip
		if (clipBottom > clipTop && (y + height < clipTop || y > clipBottom)) {
			return;
		}

		boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + headerHeight;
		hoverAnim.setTarget(hovered ? 1.0f : 0.0f);

		int headerFill = hovered
			? Theme.CARD_BG_ON
			: Theme.CARD_BG;
		GlassRenderer.panel(graphics, x, y, width, headerHeight, headerFill, Theme.BORDER);
		// Accent bar
		graphics.fill(x, y, x + 3, y + headerHeight, Theme.ACCENT);

		graphics.drawString(font, titleCache, x + 14, y + 10, Theme.WHITE, false);
		graphics.drawString(font, descCache, x + 14, y + 24, Theme.TEXT_DIM, false);
		graphics.drawString(font, expanded ? "▴" : "▾", x + width - 20, y + 14, Theme.CYAN, false);

		if (expandAnim.get() <= 0.01f) {
			return;
		}

		int contentTop = y + headerHeight;
		int contentH = height - headerHeight;
		GlassRenderer.enableScissor(graphics, x + 2, Math.max(contentTop, clipTop), width - 4,
			Math.max(0, Math.min(contentTop + contentH, clipBottom) - Math.max(contentTop, clipTop)));

		int gap = 8;
		int cardW = (width - 24 - gap) / 2;
		int cx = x + 12;
		int cy = contentTop + 8;
		int col = 0;
		int rowHeight = 0;
		for (ModuleCard card : cards) {
			int cardX = cx + col * (cardW + gap);
			int cardY = cy;
			int cardH = card.getHeight();
			// Vertical cull
			if (cardY + cardH >= clipTop && cardY <= clipBottom) {
				card.setBounds(cardX, cardY, cardW);
				card.render(graphics, font, mouseX, mouseY);
			}
			rowHeight = Math.max(rowHeight, cardH);
			col++;
			if (col == 2) {
				col = 0;
				cy += rowHeight + gap;
				rowHeight = 0;
			}
		}
		GlassRenderer.disableScissor(graphics);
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
		if (expandAnim.get() <= 0.5f) {
			return;
		}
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
