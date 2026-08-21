package dev.lvstrng.argon.module;

import dev.lvstrng.argon.utils.EncryptedString;

public enum Category {
	COMBAT(EncryptedString.of("Combat")),
	MISC(EncryptedString.of("Misc")),
	RENDER(EncryptedString.of("Render")),
	CLIENT(EncryptedString.of("Client")),
	LATENCY(EncryptedString.of("Latency")),
	LEGIT(EncryptedString.of("Legit")),
	MOVEMENT(EncryptedString.of("Movement")),
	PLAYER(EncryptedString.of("Player")),
	WORLD(EncryptedString.of("World"));
	public final CharSequence name;

	Category(CharSequence name) {
		this.name = name;
	}
}
