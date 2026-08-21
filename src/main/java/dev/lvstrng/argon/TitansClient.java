package dev.lvstrng.argon;

import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.EventManager;
import dev.lvstrng.argon.gui.ClickGui;
import dev.lvstrng.argon.managers.CommandManager;
import dev.lvstrng.argon.managers.FriendManager;
import dev.lvstrng.argon.module.ModuleManager;
import dev.lvstrng.argon.managers.ProfileManager;
import dev.lvstrng.argon.presence.PresenceTracker;
import dev.lvstrng.argon.utils.ClientBranding;
import dev.lvstrng.argon.utils.rotation.RotatorManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

import java.io.IOException;

public final class TitansClient {
	public RotatorManager rotatorManager;
	public ProfileManager profileManager;
	public ModuleManager moduleManager;
	public CommandManager commandManager;
	public PresenceTracker presenceTracker;
	public EventManager eventManager; // Legacy event manager (to be migrated in Phase 3)
	public FriendManager friendManager;
	public static MinecraftClient mc;
	public String version = " b1.1";
	public static TitansClient INSTANCE;
	public boolean guiInitialized;
	public ClickGui clickGui;
	public Screen previousScreen = null;

	public static void init() {
		try {
			System.out.println("[Titans Runtime] Starting initialization...");
			INSTANCE = new TitansClient();
		} catch (Exception e) {
			System.err.println("[Titans Runtime] Critical failure during Client initialization:");
			e.printStackTrace(); try { java.nio.file.Files.writeString(java.nio.file.Path.of(System.getProperty("user.home") + "/Desktop/titans_crash.txt"), e.toString() + "\n" + java.util.Arrays.toString(e.getStackTrace())); } catch(Exception ex) {}
		}
	}

	private TitansClient() throws InterruptedException, IOException {
		INSTANCE = this;
		mc = MinecraftClient.getInstance();
		this.eventManager = new EventManager();
		this.moduleManager = new ModuleManager();
		this.commandManager = new CommandManager();
		this.clickGui = new ClickGui();
		this.rotatorManager = new RotatorManager();
		this.profileManager = new ProfileManager();
		this.friendManager = new FriendManager();
		
		this.presenceTracker = new PresenceTracker();
		this.presenceTracker.start();

		this.getProfileManager().loadProfile();

		this.guiInitialized = false;
		ClientBranding.applyWindowBranding(mc);
		
		EventBus.register(this);
		System.out.println("[Titans Runtime] Initialization complete!");
		dev.lvstrng.argon.EventBusTest.test();
	}

	public ProfileManager getProfileManager() {
		return profileManager;
	}

	public ModuleManager getModuleManager() {
		return moduleManager;
	}

	public CommandManager getCommandManager() {
		return commandManager;
	}

	public FriendManager getFriendManager() {
		return friendManager;
	}

	public EventManager getEventManager() {
		return eventManager;
	}

	public ClickGui getClickGui() {
		return clickGui;
	}

	public PresenceTracker getPresenceTracker() {
		return presenceTracker;
	}

	public void shutdown() {
		if (profileManager != null) {
			profileManager.saveProfile();
		}
		if (presenceTracker != null) {
			presenceTracker.shutdown();
		}
		EventBus.unregister(this);
	}

	public void onClientTick() {
		// Client tick logic
	}

	public String getVersion() {
		return version;
	}
}

