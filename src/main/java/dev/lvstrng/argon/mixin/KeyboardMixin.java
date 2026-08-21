package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.events.ButtonEvent;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "onKey", at = @At("HEAD"))
	private void onPress(long window, int action, KeyInput input, CallbackInfo ci) {
		System.out.println("[TitansClient] Keyboard Mixin - window: " + window + ", action: " + action + ", input.key: " + input.key());
		if (input.key() != -1) {
			EventBus.post(new ButtonEvent(input.key(), window, action));
			dev.lvstrng.argon.event.EventManager.fire(new dev.lvstrng.argon.event.events.ButtonListener.ButtonEvent(input.key(), window, action));
		}
	}
}
