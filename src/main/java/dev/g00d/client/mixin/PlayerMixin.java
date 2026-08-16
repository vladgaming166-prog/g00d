package dev.g00d.client.mixin;

import dev.g00d.client.module.combat.Reach;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
	@Inject(method = "entityInteractionRange", at = @At("RETURN"), cancellable = true)
	private void g00d$entityReach(CallbackInfoReturnable<Double> cir) {
		if (Reach.isEntityReachEnabled()) {
			cir.setReturnValue(Reach.getReach());
		}
	}

	@Inject(method = "blockInteractionRange", at = @At("RETURN"), cancellable = true)
	private void g00d$blockReach(CallbackInfoReturnable<Double> cir) {
		if (Reach.isBlockReachEnabled()) {
			cir.setReturnValue(Reach.getReach());
		}
	}
}
