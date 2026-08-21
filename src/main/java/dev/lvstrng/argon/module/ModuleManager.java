package dev.lvstrng.argon.module;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.ButtonEvent;
import dev.lvstrng.argon.module.setting.KeybindSetting;
import dev.lvstrng.argon.utils.EncryptedString;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager implements dev.lvstrng.argon.event.events.ButtonListener {
	private final List<Module> modules = new ArrayList<>();

	public ModuleManager() {
		TitansClient.INSTANCE.getEventManager().add(dev.lvstrng.argon.event.events.ButtonListener.class, this);
		addModules();
		addKeybinds();
	}

	public static ModuleManager getInstance() {
		return TitansClient.INSTANCE.getModuleManager();
	}

	public void addModules() {
		add(new dev.lvstrng.argon.module.modules.client.ClickGUI());
		add(new dev.lvstrng.argon.module.modules.client.Friends());
		add(new dev.lvstrng.argon.module.modules.client.SelfDestruct());
		add(new dev.lvstrng.argon.module.modules.combat.AimAssist());
		add(new dev.lvstrng.argon.module.modules.combat.AnchorMacro());
		add(new dev.lvstrng.argon.module.modules.combat.AntiFireBall());
		add(new dev.lvstrng.argon.module.modules.combat.AutoClicker());
		add(new dev.lvstrng.argon.module.modules.combat.AutoCrystal());
		add(new dev.lvstrng.argon.module.modules.combat.AutoDoubleHand());
		add(new dev.lvstrng.argon.module.modules.combat.AutoGapple());
		add(new dev.lvstrng.argon.module.modules.combat.AutoHitCrystal());
		add(new dev.lvstrng.argon.module.modules.combat.AutoInventoryTotem());
		add(new dev.lvstrng.argon.module.modules.combat.AutoJumpReset());
		add(new dev.lvstrng.argon.module.modules.combat.AutoPot());
		add(new dev.lvstrng.argon.module.modules.combat.AutoPotRefill());
		add(new dev.lvstrng.argon.module.modules.combat.AutoSoup());
		add(new dev.lvstrng.argon.module.modules.combat.AutoWTap());
		add(new dev.lvstrng.argon.module.modules.combat.BowAimbot());
		add(new dev.lvstrng.argon.module.modules.combat.Criticals());
		add(new dev.lvstrng.argon.module.modules.combat.CrystalOptimizer());
		add(new dev.lvstrng.argon.module.modules.combat.DoubleAnchor());
		add(new dev.lvstrng.argon.module.modules.combat.FastBreak());
		add(new dev.lvstrng.argon.module.modules.combat.Hitbox());
		add(new dev.lvstrng.argon.module.modules.combat.HoverTotem());
		add(new dev.lvstrng.argon.module.modules.combat.KeepSprint());
		add(new dev.lvstrng.argon.module.modules.combat.KillAura());
		add(new dev.lvstrng.argon.module.modules.combat.MoreKB());
		add(new dev.lvstrng.argon.module.modules.combat.NoHitDelay());
		add(new dev.lvstrng.argon.module.modules.combat.NoMissDelay());
		add(new dev.lvstrng.argon.module.modules.combat.Reach());
		add(new dev.lvstrng.argon.module.modules.combat.ShieldDisabler());
		add(new dev.lvstrng.argon.module.modules.combat.Teams());
		add(new dev.lvstrng.argon.module.modules.combat.TotemOffhand());
		add(new dev.lvstrng.argon.module.modules.combat.TPAura());
		add(new dev.lvstrng.argon.module.modules.combat.TriggerBot());
		add(new dev.lvstrng.argon.module.modules.combat.Velocity());
		add(new dev.lvstrng.argon.module.modules.latency.BackTrack());
		add(new dev.lvstrng.argon.module.modules.latency.Blink());
		add(new dev.lvstrng.argon.module.modules.latency.Ping());
		add(new dev.lvstrng.argon.module.modules.legit.AimAssist());
		add(new dev.lvstrng.argon.module.modules.legit.AimBot());
		add(new dev.lvstrng.argon.module.modules.misc.AutoClicker());
		add(new dev.lvstrng.argon.module.modules.misc.AutoXP());
		add(new dev.lvstrng.argon.module.modules.misc.FakeLag());
		add(new dev.lvstrng.argon.module.modules.misc.Freecam());
		add(new dev.lvstrng.argon.module.modules.misc.KeyPearl());
		add(new dev.lvstrng.argon.module.modules.misc.NoBreakDelay());
		add(new dev.lvstrng.argon.module.modules.misc.NoJumpDelay());
		add(new dev.lvstrng.argon.module.modules.misc.PackSpoof());
		add(new dev.lvstrng.argon.module.modules.misc.PingSpoof());
		add(new dev.lvstrng.argon.module.modules.misc.Prevent());
		add(new dev.lvstrng.argon.module.modules.misc.Sprint());
		add(new dev.lvstrng.argon.module.modules.movement.AutoJump());
		add(new dev.lvstrng.argon.module.modules.movement.Speed());
		add(new dev.lvstrng.argon.module.modules.movement.Spider());
		add(new dev.lvstrng.argon.module.modules.movement.Strafe());
		add(new dev.lvstrng.argon.module.modules.movement.TargetStrafe());
		add(new dev.lvstrng.argon.module.modules.movement.Timer());
		add(new dev.lvstrng.argon.module.modules.player.AntiHunger());
		add(new dev.lvstrng.argon.module.modules.player.AutoEat());
		add(new dev.lvstrng.argon.module.modules.player.AutoEnderPearl());
		add(new dev.lvstrng.argon.module.modules.player.AutoRespawn());
		add(new dev.lvstrng.argon.module.modules.player.AutoTool());
		add(new dev.lvstrng.argon.module.modules.player.ChestStealer());
		add(new dev.lvstrng.argon.module.modules.player.Crafter());
		add(new dev.lvstrng.argon.module.modules.player.FastUse());
		add(new dev.lvstrng.argon.module.modules.player.GuiMove());
		add(new dev.lvstrng.argon.module.modules.player.InventoryManager());
		add(new dev.lvstrng.argon.module.modules.render.BlockAnimation());
		add(new dev.lvstrng.argon.module.modules.render.Blur());
		add(new dev.lvstrng.argon.module.modules.render.BreakIndicator());
		add(new dev.lvstrng.argon.module.modules.render.Chams());
		add(new dev.lvstrng.argon.module.modules.render.CustomCape());
		add(new dev.lvstrng.argon.module.modules.render.CustomGlint());
		add(new dev.lvstrng.argon.module.modules.render.CustomItemPos());
		add(new dev.lvstrng.argon.module.modules.render.CustomName());
		add(new dev.lvstrng.argon.module.modules.render.CustomZoom());
		add(new dev.lvstrng.argon.module.modules.render.FullBright());
		add(new dev.lvstrng.argon.module.modules.render.Hotbar());
		add(new dev.lvstrng.argon.module.modules.render.HUD());
		add(new dev.lvstrng.argon.module.modules.render.ItemESP());
		add(new dev.lvstrng.argon.module.modules.render.NoBounce());
		add(new dev.lvstrng.argon.module.modules.render.Notifications());
		add(new dev.lvstrng.argon.module.modules.render.OldNotification());
		add(new dev.lvstrng.argon.module.modules.render.Particles());
		add(new dev.lvstrng.argon.module.modules.render.PlayerESP());
		add(new dev.lvstrng.argon.module.modules.render.StorageEsp());
		add(new dev.lvstrng.argon.module.modules.render.SwingAnimation());
		add(new dev.lvstrng.argon.module.modules.render.TargetHud());
		add(new dev.lvstrng.argon.module.modules.render.TntESP());
		add(new dev.lvstrng.argon.module.modules.world.Scaffold());

	}

	public Module getModuleByName(String name) {
		for (Module m : modules) {
			if (m.getName().toString().equalsIgnoreCase(name)) return m;
		}
		return null;
	}

	public <T extends Module> T getModule(Class<T> moduleClass) {
		for (Module module : modules) {
			if (moduleClass.isInstance(module)) {
				return moduleClass.cast(module);
			}
		}
		return null;
	}

	public void add(Module module) {
		modules.add(module);
		
	}

	public List<Module> getEnabledModules() { return modules.stream().filter(Module::isEnabled).toList(); }

	public List<Module> getModules() {
		return modules;
	}

	public List<Module> getModulesInCategory(Category category) {
		return modules.stream()
				.filter(module -> module.getCategory() == category)
				.toList();
	}

		public void addKeybinds() {
		for (Module module : modules)
			module.addSetting(new KeybindSetting(EncryptedString.of("Keybind"), module.getKey(), true).setDescription(EncryptedString.of("Key to enabled the module")));
	}

	@Override
	public void onButtonPress(dev.lvstrng.argon.event.events.ButtonListener.ButtonEvent event) {
		System.out.println("[TitansClient] onButtonPress: " + event.button + " action: " + event.action);
		modules.forEach(module -> {
			if(module.getKey() == event.button && event.action == GLFW.GLFW_PRESS)
				module.toggle();
		});
	}
}





