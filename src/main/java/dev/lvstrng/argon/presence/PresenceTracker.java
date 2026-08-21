package dev.lvstrng.argon.presence;

import dev.lvstrng.argon.bridge.NativeBridge;
import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public final class PresenceTracker {
	private static final long DEBOUNCE_DELAY_MS = 400;

	private MinecraftClient mc;
	private PresenceState lastState;
	private PresenceState pendingState;
	private long stateChangeTime;

	public PresenceTracker() {
	}

	public void start() {
		NativeBridge.init();
		this.mc = MinecraftClient.getInstance();
		publishIfChanged(detectState(), true);
		EventBus.register(this);
	}

	@Subscribe
	public void onTick(TickEvent event) {
		if (event.getPhase() == TickEvent.Phase.END) {
			publishIfChanged(detectState(), false);
		}
	}

	public void shutdown() {
		EventBus.unregister(this);
		NativeBridge.shutdown();
	}

	private void publishIfChanged(PresenceState currentState, boolean force) {
		if (currentState == null) {
			return;
		}

		if (force) {
			lastState = currentState;
			pendingState = currentState;
			NativeBridge.updateDiscordPresence(currentState);
			return;
		}

		if (!currentState.equals(pendingState)) {
			// State has changed, start debounce timer
			pendingState = currentState;
			stateChangeTime = System.currentTimeMillis();
		} else if (!currentState.equals(lastState)) {
			// State is stable, check timer
			if (System.currentTimeMillis() - stateChangeTime >= DEBOUNCE_DELAY_MS) {
				lastState = currentState;
				NativeBridge.updateDiscordPresence(currentState);
			}
		}
	}

	private PresenceState detectState() {
		if (mc == null || mc.world == null || mc.player == null) {
			return new PresenceState(PresenceMode.MAIN_MENU, null);
		}

		if (mc.isInSingleplayer()) {
			return new PresenceState(PresenceMode.SINGLEPLAYER, null);
		}

		ServerInfo serverInfo = mc.getCurrentServerEntry();
		if (serverInfo != null) {
			return new PresenceState(PresenceMode.MULTIPLAYER, serverInfo.address);
		}

		return new PresenceState(PresenceMode.REALMS, null);
	}
}
