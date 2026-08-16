package dev.g00d.client.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional hook point for future key handling. Kept minimal and safe.
 */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"))
	private void g00d$onKeyPress(long window, int action, KeyEvent keyEvent, CallbackInfo ci) {
		// Intentionally empty — KeybindManager handles menu/module binds on client tick.
	}
}
