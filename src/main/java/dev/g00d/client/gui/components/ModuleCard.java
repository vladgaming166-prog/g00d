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
import dev.g00d.client.util.ColorUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public final class ModuleCard {
	private final Module module;
	private final ToggleSwitch toggle = new ToggleSwitch();
	private final Animation expandAnim = new Animation(0.0f, 12.0f);
	private final List<Object> controls = new ArrayList<>();
	private boolean expanded;
	private int x;
	private int y;
	private int width;
	private final int baseHeight = 54;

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
		for (Object control : controls) {
			if (control instanceof BooleanControl booleanControl) {
				booleanControl.tick();
			}
		}
	}

	public int getHeight() {
		int settingsHeight = 0;
		for (Object control : controls) {
			settingsHeight += heightOf(control) + 4;
		}
		return baseHeight + (int) (settingsHeight * expandAnim.get()) + (expandAnim.get() > 0.01f ? 8 : 0);
	}

	public void render(GuiGraphics graphics, Font font, int mouseX, int mouseY) {
		int height = getHeight();
		int fill = module.isEnabled()
			? ColorUtil.withAlpha(Theme.PRIMARY, 70)
			: ColorUtil.withAlpha(Theme.NAVY, 160);
		GlassRenderer.frostedPanel(graphics, x, y, width, height, 10, fill, Theme.BORDER);
		graphics.drawString(font, module.getName(), x + 12, y + 10, Theme.WHITE, false);
		graphics.drawString(font, trim(font, module.getDescription(), width - 90), x + 12, y + 24, Theme.TEXT_DIM, false);

		toggle.setBounds(x + width - 46, y + 12);
		toggle.render(graphics);

		int settingsBtnX = x + width - 70;
		GlassRenderer.roundedRect(graphics, settingsBtnX, y + 34, 18, 12, 3,
			ColorUtil.withAlpha(Theme.CYAN, expanded ? 140 : 70));
		graphics.drawString(font, expanded ? "▾" : "▸", settingsBtnX + 5, y + 35, Theme.TEXT, false);

		if (expandAnim.get() > 0.01f) {
			int cy = y + baseHeight;
			GlassRenderer.enableScissor(graphics, x + 8, y + baseHeight - 2, width - 16, height - baseHeight + 2);
			for (Object control : controls) {
				layoutControl(control, x + 12, cy, width - 24);
				renderControl(control, graphics, font, mouseX, mouseY);
				cy += heightOf(control) + 4;
			}
			GlassRenderer.disableScissor(graphics);
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		toggle.setBounds(x + width - 46, y + 12);
		if (toggle.mouseClicked(mouseX, mouseY)) {
			module.toggle();
			return true;
		}
		int settingsBtnX = x + width - 70;
		if (mouseX >= settingsBtnX && mouseX <= settingsBtnX + 18 && mouseY >= y + 34 && mouseY <= y + 46) {
			expanded = !expanded;
			return true;
		}
		if (expandAnim.get() > 0.5f) {
			int cy = y + baseHeight;
			for (Object control : controls) {
				layoutControl(control, x + 12, cy, width - 24);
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
			layoutControl(control, x + 12, cy, width - 24);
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

	private static String trim(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String ellipsis = "...";
		int ellipsisWidth = font.width(ellipsis);
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			builder.append(text.charAt(i));
			if (font.width(builder.toString()) + ellipsisWidth > maxWidth) {
				builder.setLength(Math.max(0, builder.length() - 1));
				builder.append(ellipsis);
				break;
			}
		}
		return builder.toString();
	}
}
