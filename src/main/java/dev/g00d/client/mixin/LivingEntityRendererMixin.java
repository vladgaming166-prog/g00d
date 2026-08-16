package dev.g00d.client.mixin;

import dev.g00d.client.G00DClient;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState> {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
		at = @At("RETURN"))
	private void g00d$friendOutline(T entity, S state, float tickDelta, CallbackInfo ci) {
		if (G00DClient.get() == null || G00DClient.get().friends() == null) {
			return;
		}
		if (entity instanceof Player player && G00DClient.get().friends().isFriend(player)) {
			state.outlineColor = G00DClient.get().friends().getHighlightColor();
		}
	}
}
