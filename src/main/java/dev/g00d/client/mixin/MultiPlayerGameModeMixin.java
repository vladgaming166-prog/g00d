package dev.g00d.client.mixin;

import dev.g00d.client.G00DClient;
import dev.g00d.client.event.events.AttackEvent;
import dev.g00d.client.module.Module;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
	@Inject(method = "attack", at = @At("HEAD"), cancellable = true)
	private void g00d$attack(Player player, Entity target, CallbackInfo ci) {
		if (G00DClient.get() == null) {
			return;
		}
		AttackEvent event = new AttackEvent(target);
		G00DClient.get().events().post(event);
		if (event.isCancelled()) {
			ci.cancel();
		}
	}

	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void g00d$useItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult,
								CallbackInfoReturnable<InteractionResult> cir) {
		Module scaffold = module("Scaffold");
		if (scaffold != null && scaffold.isEnabled()) {
			// Bridging modules can observe block place attempts here.
		}
	}

	@Inject(method = "startDestroyBlock", at = @At("HEAD"))
	private void g00d$startDestroyBlock(net.minecraft.core.BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		Module speedMine = module("SpeedMine");
		if (speedMine != null && speedMine.isEnabled()) {
			// SpeedMine module can extend this hook later.
		}
	}

	private static Module module(String name) {
		if (G00DClient.get() == null || G00DClient.get().modules() == null) {
			return null;
		}
		return G00DClient.get().modules().getByName(name);
	}
}
