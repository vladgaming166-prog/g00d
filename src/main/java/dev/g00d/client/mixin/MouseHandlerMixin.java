package dev.g00d.client.mixin;

import dev.g00d.client.util.CpsTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Inject(method = "onButton", at = @At("HEAD"))
	private void g00d$onButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
		if (action != GLFW.GLFW_PRESS) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.screen != null) {
			return;
		}
		int button = buttonInfo.button();
		if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			CpsTracker.get().registerLeftClick();
		} else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			CpsTracker.get().registerRightClick();
		}
	}
}
