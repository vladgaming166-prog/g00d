package dev.g00d.client.module;

import dev.g00d.client.module.bridging.*;
import dev.g00d.client.module.combat.*;
import dev.g00d.client.module.movement.*;
import dev.g00d.client.module.render.*;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ModuleManager {
	private final Map<String, Module> modules = new LinkedHashMap<>();

	public void register(Module module) {
		modules.put(module.getName().toLowerCase(Locale.ROOT), module);
	}

	public void registerDefaults() {
		// Combat
		register(new CrystalAura());
		register(new PvpAura());
		register(new TargetAura());
		register(new AutoAttack());
		register(new AimAssist());
		register(new AutoClicker());
		register(new TriggerBot());
		register(new Criticals());
		register(new Hitbox());
		register(new Reach());
		register(new Velocity());
		register(new Knockback());
		register(new AutoBlock());
		register(new ShieldAssist());
		register(new WeaponSwitcher());
		register(new AutoTotem());
		register(new TotemPopCounter());
		register(new Surround());
		register(new AutoTrap());
		register(new HoleFill());
		register(new AutoCrystal());
		register(new CrystalPlacementHelper());
		register(new CrystalBreakHelper());
		register(new BedDefenseHelper());
		register(new TargetSelectorModule());
		register(new FriendSystem());
		register(new EnemyHighlight());

		// Movement
		register(new Sprint());
		register(new AutoSprint());
		register(new SafeWalk());
		register(new Step());
		register(new JumpAssist());
		register(new VelocitySettings());
		register(new InventoryMove());
		register(new NoSlow());
		register(new FastUse());
		register(new FastEat());
		register(new FastPlace());
		register(new FastBreak());

		// Render
		register(new LegitLook());
		register(new PlayerEsp());
		register(new EntityEsp());
		register(new Nametags());
		register(new HealthBars());
		register(new ArmorHudModule());
		register(new PotionEffectsHud());
		register(new TargetHudModule());
		register(new DamageIndicators());
		register(new HitIndicators());
		register(new CrosshairCustomizer());
		register(new Keystrokes());
		register(new CpsCounter());
		register(new FpsCounter());
		register(new PingDisplay());
		register(new Coordinates());
		register(new DirectionHud());
		register(new InventoryHud());
		register(new PotionHudModule());

		// Bridging
		register(new NormalBridge());
		register(new FastBridge());
		register(new SpeedBridge());
		register(new BreezilyBridge());
		register(new NinjaBridge());
		register(new TellyBridge());
		register(new GodBridge());
		register(new DiagonalBridge());
		register(new SafeBridge());
		register(new ScaffoldAssist());
		register(new BridgeAssist());
		register(new BlockPlacementAssistant());
		register(new BlockSelection());
		register(new AutoBlockSelection());
		register(new BridgeDirection());
		register(new BridgeRotation());
		register(new BridgeTiming());
		register(new PlacementDelay());
		register(new SprintControl());
		register(new JumpTiming());
		register(new SneakTiming());
		register(new EdgeDetection());
		register(new FallProtection());
		register(new BlockPrediction());
		register(new PlacementPreview());
		register(new BridgingHudModule());
		register(new BridgingCps());
		register(new BridgingSpeed());
		register(new TimingIndicator());
	}

	public Optional<Module> get(String name) {
		if (name == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(modules.get(name.toLowerCase(Locale.ROOT)));
	}

	public Module getByName(String name) {
		return get(name).orElse(null);
	}

	public List<Module> getAll() {
		return Collections.unmodifiableList(new ArrayList<>(modules.values()));
	}

	public List<Module> getByCategory(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getByUiCategory(UiCategory uiCategory) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.getUiCategory() == uiCategory) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getEnabled() {
		List<Module> result = new ArrayList<>();
		for (Module module : modules.values()) {
			if (module.isEnabled()) {
				result.add(module);
			}
		}
		return result;
	}

	public void toggle(String name) {
		get(name).ifPresent(Module::toggle);
	}

	public void onTick(Minecraft client) {
		for (Module module : modules.values()) {
			if (module.isEnabled()) {
				module.onTick(client);
			}
		}
	}

	/** Zero-allocation HUD overlay dispatch. */
	public void renderEnabledHud(net.minecraft.client.gui.GuiGraphics graphics, net.minecraft.client.DeltaTracker delta) {
		for (Module module : modules.values()) {
			if (module.isEnabled() && module.rendersHud()) {
				module.onHudRender(graphics, delta);
			}
		}
	}
}
