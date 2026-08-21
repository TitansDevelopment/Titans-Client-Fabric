package dev.lvstrng.argon.presence;

import java.util.Objects;

public record PresenceState(PresenceMode mode, String serverAddress) {
	public String toDiscordText() {
		return switch (mode) {
			case MAIN_MENU -> "Main Menu";
			case SINGLEPLAYER -> "Cheating in Singleplayer";
			case MULTIPLAYER -> "Cheating on " + safeServerAddress();
			case REALMS -> "Cheating on Realms";
		};
	}

	private String safeServerAddress() {
		if (serverAddress == null || serverAddress.isBlank()) {
			return "Multiplayer";
		}

		return serverAddress;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof PresenceState state)) {
			return false;
		}
		return mode == state.mode && Objects.equals(safeServerAddress(), state.safeServerAddress());
	}

	@Override
	public int hashCode() {
		return Objects.hash(mode, safeServerAddress());
	}
}
