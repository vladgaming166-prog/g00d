package dev.g00d.client.mixin;

import dev.g00d.client.module.combat.Knockback;
import dev.g00d.client.module.combat.Velocity;
import dev.g00d.client.module.movement.VelocitySettings;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "knockback", at = @At("TAIL"))
	private void g00d$scaleKnockback(double strength, double x, double z, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || self != client.player) {
			return;
		}
		double h = 1.0;
		double v = 1.0;
		if (Velocity.isActive()) {
			h *= Velocity.getHorizontalFactor();
			v *= Velocity.getVerticalFactor();
		}
		if (Knockback.isActive()) {
			h *= Knockback.getHorizontalFactor();
			v *= Knockback.getVerticalFactor();
		}
		if (VelocitySettings.isActive()) {
			h *= VelocitySettings.getH();
			v *= VelocitySettings.getV();
		}
		if (h == 1.0 && v == 1.0) {
			return;
		}
		Vec3 delta = self.getDeltaMovement();
		self.setDeltaMovement(delta.x * h, delta.y * v, delta.z * h);
	}
}
