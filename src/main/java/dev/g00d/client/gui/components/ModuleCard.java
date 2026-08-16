package dev.g00d.client.gui.components;

import dev.g00d.client.gui.render.Animation;
import dev.g00d.client.gui.render.GlassRenderer;
import dev.g00d.client.gui.theme.Theme;
import dev.g00d.client.module.Module;
import dev.g00d.client.setting.BooleanSetting;
import dev.g00d.client.setting.ColorSetting;
import dev.g00d.client.setting.EnumSetting;
import dev.g00d.client.setting.KeybindSetting;
import dev.g00d.client.setting.ModeSetting;
import dev.g00d.client.setting.NumberSetting;
import dev.g00d.client.setting.Setting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public final class ModuleCard {
	private final Module module;
	private final ToggleSwitch toggle = new ToggleSwitch();
	private final Animation expandAnim = new Animation(0.0f, 14.0f);
	private final List<Object> controls = new ArrayList<>();
	private boolean expanded;
	private int x;
	private int y;
	private int width;
	private final int baseHeight = 48;
	private String trimmedDesc = "";
	private int trimmedForWidth = -1;

	public ModuleCard(Module module) {
		this.module = module;
		for (Setting<?> setting : module.getSettings()) {
			if (setting == module.getKeybind()) {
				controls.add(new KeybindControl(module.getKeybind()));
			} else if (setting instanceof BooleanSetting booleanSetting) {
				controls.add(new BooleanControl(booleanSetting));
			} else if (setting instanceof NumberSetting numberSetting) {
				controls.add(new SliderControl(numberSetting));
			} else if (setting instanceof ModeSetting || setting instanceof EnumSetting<?>) {
				controls.add(new ModeControl(setting));
			} else if (setting instanceof KeybindSetting keybindSetting) {
				controls.add(new KeybindControl(keybindSetting));
			} else if (setting instanceof ColorSetting colorSetting) {
				controls.add(new ColorControl(colorSetting));
			}
		}
	}

	public void setBounds(int x, int y, int width) {
		this.x = x;
		this.y = y;
		this.width = width;
	}

	public void tick() {
		toggle.setState(module.isEnabled());
		toggle.tick();
		expandAnim.setTarget(expanded ? 1.0f : 0.0f);
		expandAnim.update(1.0f);
		if (expandAnim.get() > 0.01f) {
			for (Object control : controls) {
				if (control instanceof BooleanControl booleanControl) {
					booleanControl.tick();
				}
			}
		}
	}

	public int getHeight() {
		if (expandAnim.get() < 0.01f) {
			return baseHeight;
		}
		int settingsHeight = 0;
		for (Object control : controls) {
			settingsHeight += heightOf(control) + 4;
		}
		return baseHeight + (int) (settingsHeight * expandAnim.get()) + 6;
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		int height = getHeight();
		int fill = module.isEnabled() ? Theme.CARD_BG_ON : Theme.CARD_BG;
		// Cheap panel — no multi-layer glass on every card
		GlassRenderer.panel(graphics, x, y, width, height, fill, Theme.BORDER);
		if (module.isEnabled()) {
			graphics.fill(x, y, x + 2, y + height, Theme.CYAN);
		}

		graphics.drawString(font, module.getName(), x + 10, y + 8, Theme.WHITE, false);
		ensureTrimmed(font);
		graphics.drawString(font, trimmedDesc, x + 10, y + 22, Theme.TEXT_DIM, false);

		toggle.setBounds(x + width - 44, y + 10);
		toggle.render(graphics);

		int settingsBtnX = x + width - 68;
		GlassRenderer.panel(graphics, settingsBtnX, y + 32, 16, 10,
			expanded ? Theme.ACCENT : Theme.NAVY, Theme.BORDER);
		graphics.drawString(font, expanded ? "▾" : "▸", settingsBtnX + 4, y + 31, Theme.TEXT, false);

		if (expandAnim.get() > 0.01f) {
			int cy = y + baseHeight;
			for (Object control : controls) {
				layoutControl(control, x + 10, cy, width - 20);
				renderControl(control, graphics, font, mouseX, mouseY);
				cy += heightOf(control) + 4;
			}
		}
	}

	private void ensureTrimmed(Font font) {
		int max = width - 86;
		if (max == trimmedForWidth && !trimmedDesc.isEmpty()) {
			return;
		}
		trimmedForWidth = max;
		String text = module.getDescription();
		if (font.width(text) <= max) {
			trimmedDesc = text;
			return;
		}
		String ellipsis = "...";
		int ellipsisWidth = font.width(ellipsis);
		StringBuilder builder = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			builder.append(text.charAt(i));
			if (font.width(builder.toString()) + ellipsisWidth > max) {
				builder.setLength(Math.max(0, builder.length() - 1));
				builder.append(ellipsis);
				break;
			}
		}
		trimmedDesc = builder.toString();
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		toggle.setBounds(x + width - 44, y + 10);
		if (toggle.mouseClicked(mouseX, mouseY)) {
			module.toggle();
			return true;
		}
		int settingsBtnX = x + width - 68;
		if (mouseX >= settingsBtnX && mouseX <= settingsBtnX + 16 && mouseY >= y + 32 && mouseY <= y + 42) {
			expanded = !expanded;
			return true;
		}
		if (expandAnim.get() > 0.5f) {
			int cy = y + baseHeight;
			for (Object control : controls) {
				layoutControl(control, x + 10, cy, width - 20);
				if (clickControl(control, mouseX, mouseY, button)) {
					return true;
				}
				cy += heightOf(control) + 4;
			}
		}
		return false;
	}

	public void mouseDragged(double mouseX, double mouseY, int button) {
		if (expandAnim.get() <= 0.5f) {
			return;
		}
		int cy = y + baseHeight;
		for (Object control : controls) {
			layoutControl(control, x + 10, cy, width - 20);
			if (control instanceof SliderControl sliderControl) {
				sliderControl.mouseDragged(mouseX);
			}
			cy += heightOf(control) + 4;
		}
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		for (Object control : controls) {
			if (control instanceof SliderControl sliderControl) {
				sliderControl.mouseReleased();
			}
		}
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		for (Object control : controls) {
			if (control instanceof KeybindControl keybindControl && keybindControl.keyPressed(keyCode)) {
				return true;
			}
		}
		return false;
	}

	private static void layoutControl(Object control, int x, int y, int width) {
		if (control instanceof BooleanControl c) c.setBounds(x, y, width);
		else if (control instanceof SliderControl c) c.setBounds(x, y, width);
		else if (control instanceof ModeControl c) c.setBounds(x, y, width);
		else if (control instanceof KeybindControl c) c.setBounds(x, y, width);
		else if (control instanceof ColorControl c) c.setBounds(x, y, width);
	}

	private static void renderControl(Object control, GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		if (control instanceof BooleanControl c) c.render(graphics, font, mouseX, mouseY);
		else if (control instanceof SliderControl c) c.render(graphics, font, mouseX, mouseY);
		else if (control instanceof ModeControl c) c.render(graphics, font, mouseX, mouseY);
		else if (control instanceof KeybindControl c) c.render(graphics, font, mouseX, mouseY);
		else if (control instanceof ColorControl c) c.render(graphics, font, mouseX, mouseY);
	}

	private static boolean clickControl(Object control, double mouseX, double mouseY, int button) {
		if (control instanceof BooleanControl c) return c.mouseClicked(mouseX, mouseY);
		if (control instanceof SliderControl c) return c.mouseClicked(mouseX, mouseY);
		if (control instanceof ModeControl c) return c.mouseClicked(mouseX, mouseY, button);
		if (control instanceof KeybindControl c) return c.mouseClicked(mouseX, mouseY, button);
		if (control instanceof ColorControl c) return c.mouseClicked(mouseX, mouseY, button);
		return false;
	}

	private static int heightOf(Object control) {
		if (control instanceof BooleanControl c) return c.getHeight();
		if (control instanceof SliderControl c) return c.getHeight();
		if (control instanceof ModeControl c) return c.getHeight();
		if (control instanceof KeybindControl c) return c.getHeight();
		if (control instanceof ColorControl c) return c.getHeight();
		return 18;
	}
}
