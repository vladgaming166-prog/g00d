package dev.g00d.client.module.movement;

import dev.g00d.client.module.Category;
import dev.g00d.client.module.Module;
import dev.g00d.client.module.UiCategory;
import dev.g00d.client.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Step extends Module {
	private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath("g00d-client", "step_height");

	private final NumberSetting height = addSetting(new NumberSetting("Height", "Step height", 1.0, 0.6, 2.5, 0.1));

	public Step() {
		super("Step", "Increase step height", Category.MOVEMENT, UiCategory.PVP_GOD);
	}

	@Override
	public void onEnable() {
		apply(Minecraft.getInstance());
	}

	@Override
	public void onDisable() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) return;
		AttributeInstance attr = client.player.getAttribute(Attributes.STEP_HEIGHT);
		if (attr != null) attr.removeModifier(MODIFIER_ID);
	}

	@Override
	public void onTick(Minecraft client) {
		apply(client);
	}

	private void apply(Minecraft client) {
		if (client.player == null) return;
		AttributeInstance attr = client.player.getAttribute(Attributes.STEP_HEIGHT);
		if (attr == null) return;
		attr.removeModifier(MODIFIER_ID);
		double base = attr.getBaseValue();
		double add = Math.max(0.0, height.getValue() - base);
		attr.addTransientModifier(new AttributeModifier(MODIFIER_ID, add, AttributeModifier.Operation.ADD_VALUE));
	}
}
