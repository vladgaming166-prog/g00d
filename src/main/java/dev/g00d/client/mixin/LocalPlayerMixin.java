package dev.g00d.client.mixin;

import dev.g00d.client.G00DClient;
import dev.g00d.client.module.Module;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
	@Inject(method = "aiStep", at = @At("HEAD"))
	private void g00d$aiStep(CallbackInfo ci) {
		// InventoryMove / movement modules can hook here once registered.
		Module inventoryMove = module("InventoryMove");
		if (inventoryMove != null && inventoryMove.isEnabled()) {
			LocalPlayer self = (LocalPlayer) (Object) this;
			if (net.minecraft.client.Minecraft.getInstance().screen != null) {
				self.input.tick();
			}
		}
	}

	@Inject(method = "isSlowDueToUsingItem", at = @At("RETURN"), cancellable = true)
	private void g00d$noSlow(CallbackInfoReturnable<Boolean> cir) {
		Module noSlow = module("NoSlow");
		if (noSlow != null && noSlow.isEnabled() && Boolean.TRUE.equals(cir.getReturnValue())) {
			cir.setReturnValue(false);
		}
	}

	private static Module module(String name) {
		if (G00DClient.get() == null || G00DClient.get().modules() == null) {
			return null;
		}
		return G00DClient.get().modules().getByName(name);
	}
}
