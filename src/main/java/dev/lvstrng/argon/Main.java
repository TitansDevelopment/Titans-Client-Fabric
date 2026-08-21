package dev.lvstrng.argon;

import net.fabricmc.api.ModInitializer;

import java.io.IOException;

public final class Main implements ModInitializer {
	@Override
	public void onInitialize() {
		TitansClient.init();
	}
}
