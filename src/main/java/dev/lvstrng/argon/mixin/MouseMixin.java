package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.EventManager;
import dev.lvstrng.argon.event.events.ButtonListener;
import dev.lvstrng.argon.event.events.MouseMoveListener;
import dev.lvstrng.argon.event.events.MouseUpdateListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {
	@Shadow @Final private MinecraftClient client;
	@Shadow public abstract double getX();
	@Shadow public abstract double getY();

	@Unique private double titansClient$lastMouseX;
	@Unique private double titansClient$lastMouseY;
	@Unique private boolean titansClient$initialized;
	@Unique private final int[] titansClient$buttonStates = new int[GLFW.GLFW_MOUSE_BUTTON_LAST + 1];

	@Inject(method = "tick", at = @At("TAIL"))
	private void onMouseUpdate(CallbackInfo ci) {
		dev.lvstrng.argon.event.events.MouseUpdateListener.MouseUpdateEvent updateEvent = new dev.lvstrng.argon.event.events.MouseUpdateListener.MouseUpdateEvent();
		dev.lvstrng.argon.event.EventBus.post(updateEvent);
		dev.lvstrng.argon.event.EventManager.fire(updateEvent);
		
		long window = client.getWindow().getHandle();
		double x = getX();
		double y = getY();

		if (!titansClient$initialized) {
			titansClient$initialized = true;
			titansClient$lastMouseX = x;
			titansClient$lastMouseY = y;

			for (int button = 0; button < titansClient$buttonStates.length; button++) {
				titansClient$buttonStates[button] = GLFW.glfwGetMouseButton(window, button);
			}
			return;
		}

		if (x != titansClient$lastMouseX || y != titansClient$lastMouseY) {
			titansClient$lastMouseX = x;
			titansClient$lastMouseY = y;
			dev.lvstrng.argon.event.events.MouseMoveListener.MouseMoveEvent moveEvent = new dev.lvstrng.argon.event.events.MouseMoveListener.MouseMoveEvent(window, x, y);
			dev.lvstrng.argon.event.EventBus.post(moveEvent);
			dev.lvstrng.argon.event.EventManager.fire(moveEvent);
		}

		for (int button = 0; button < titansClient$buttonStates.length; button++) {
			int state = GLFW.glfwGetMouseButton(window, button);
			if (state != titansClient$buttonStates[button]) {
				titansClient$buttonStates[button] = state;
				dev.lvstrng.argon.event.EventBus.post(new dev.lvstrng.argon.event.events.ButtonEvent(button, window, state));
				dev.lvstrng.argon.event.EventManager.fire(new dev.lvstrng.argon.event.events.ButtonListener.ButtonEvent(button, window, state));
			}
		}
	}
}
