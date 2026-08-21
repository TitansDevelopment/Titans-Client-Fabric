package dev.lvstrng.argon.bridge;

import dev.lvstrng.argon.presence.PresenceState;

public final class NativeBridge {
	private static final String NATIVE_LIBRARY_NAME = "titans_native";
	private static final String DISCORD_APPLICATION_ID = "1491950179710927139";

	private static boolean libraryLoaded;
	private static boolean initialized;

	private NativeBridge() {
	}

	public static synchronized void init() {
		if (initialized) {
			return;
		}

		if (!loadNativeLibrary()) {
			return;
		}

		try {
			nativeInit(DISCORD_APPLICATION_ID);
			initialized = true;
		} catch (UnsatisfiedLinkError ignored) {
			initialized = false;
		}
	}

	public static synchronized void shutdown() {
		if (!initialized) {
			return;
		}

		try {
			nativeShutdown();
		} catch (UnsatisfiedLinkError ignored) {
		} finally {
			initialized = false;
		}
	}

	public static void updateDiscordPresence(PresenceState state) {
		if (!initialized || state == null) {
			return;
		}

		try {
			nativeUpdateDiscordPresence(state.toDiscordText());
		} catch (UnsatisfiedLinkError ignored) {
		}
	}

	private static boolean loadNativeLibrary() {
		if (libraryLoaded) {
			return true;
		}

		try {
			System.loadLibrary(NATIVE_LIBRARY_NAME);
			libraryLoaded = true;
			return true;
		} catch (UnsatisfiedLinkError ignored) {
			return false;
		}
	}

	private static native void nativeInit(String applicationId);

	private static native void nativeShutdown();

	private static native void nativeUpdateDiscordPresence(String text);
}
