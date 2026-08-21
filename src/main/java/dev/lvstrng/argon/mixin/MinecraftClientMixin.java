package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.EventManager;
import dev.lvstrng.argon.event.events.*;
import dev.lvstrng.argon.utils.MouseSimulation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
	@Shadow
	@Nullable
	public ClientWorld world;

	@Shadow
	@Final
	private Window window;

	@Inject(method = "tick", at = @At("HEAD"))
	private void onTick(CallbackInfo ci) {
		if (TitansClient.INSTANCE != null) {
			TitansClient.INSTANCE.onClientTick();
		}

		if (world != null) {
			dev.lvstrng.argon.event.EventBus.post(new dev.lvstrng.argon.event.events.TickEvent(dev.lvstrng.argon.event.events.TickEvent.Phase.START));
			dev.lvstrng.argon.event.EventManager.fire(new dev.lvstrng.argon.event.events.TickListener.TickEvent());
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void onTickTail(CallbackInfo ci) {
		if (world != null) {
			dev.lvstrng.argon.event.EventBus.post(new dev.lvstrng.argon.event.events.TickEvent(dev.lvstrng.argon.event.events.TickEvent.Phase.END));
		}
	}

	@Inject(method = "onResolutionChanged", at = @At("HEAD"))
	private void onResolutionChanged(CallbackInfo ci) {
		dev.lvstrng.argon.event.EventManager.fire(new dev.lvstrng.argon.event.events.ResolutionListener.ResolutionEvent(this.window));
	}

	@Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
	private void onItemUse(CallbackInfo ci) {
		dev.lvstrng.argon.event.events.ItemUseEvent event = new dev.lvstrng.argon.event.events.ItemUseEvent();
		dev.lvstrng.argon.event.events.ItemUseListener.ItemUseEvent oldEvent = new dev.lvstrng.argon.event.events.ItemUseListener.ItemUseEvent();

		dev.lvstrng.argon.event.EventBus.post(event);
		dev.lvstrng.argon.event.EventManager.fire(oldEvent);
		
		if (event.isCancelled() || oldEvent.isCancelled()) ci.cancel();

		if (MouseSimulation.isMouseButtonPressed(GLFW.GLFW_MOUSE_BUTTON_RIGHT)) {
			MouseSimulation.mouseButtons.put(GLFW.GLFW_MOUSE_BUTTON_RIGHT, false);
			ci.cancel();
		}
	}

	@Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
	private void onAttack(CallbackInfoReturnable<Boolean> cir) {
		net.minecraft.entity.Entity target = null;
		if (net.minecraft.client.MinecraftClient.getInstance().crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult ehr) {
			target = ehr.getEntity();
		}
		AttackEvent event = new AttackEvent(target);
		dev.lvstrng.argon.event.events.AttackListener.AttackEvent oldEvent = new dev.lvstrng.argon.event.events.AttackListener.AttackEvent();

		dev.lvstrng.argon.event.EventBus.post(event);
		dev.lvstrng.argon.event.EventManager.fire(oldEvent);
		
		if (event.isCancelled() || oldEvent.isCancelled()) cir.setReturnValue(false);

		if (MouseSimulation.isMouseButtonPressed(GLFW.GLFW_MOUSE_BUTTON_1)) {
			MouseSimulation.mouseButtons.put(GLFW.GLFW_MOUSE_BUTTON_1, false);
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
	private void onBlockBreaking(boolean breaking, CallbackInfo ci) {
		net.minecraft.util.math.BlockPos blockPos = null;
		net.minecraft.util.math.Direction direction = null;
		if (net.minecraft.client.MinecraftClient.getInstance().crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult bhr) {
			blockPos = bhr.getBlockPos();
			direction = bhr.getSide();
		}
		dev.lvstrng.argon.event.events.BlockBreakingEvent event = new dev.lvstrng.argon.event.events.BlockBreakingEvent(blockPos, direction);
		dev.lvstrng.argon.event.events.BlockBreakingListener.BlockBreakingEvent oldEvent = new dev.lvstrng.argon.event.events.BlockBreakingListener.BlockBreakingEvent();

		dev.lvstrng.argon.event.EventBus.post(event);
		dev.lvstrng.argon.event.EventManager.fire(oldEvent);
		
		if (event.isCancelled() || oldEvent.isCancelled()) ci.cancel();

		if (MouseSimulation.isMouseButtonPressed(GLFW.GLFW_MOUSE_BUTTON_1)) {
			MouseSimulation.mouseButtons.put(GLFW.GLFW_MOUSE_BUTTON_1, false);
			ci.cancel();
		}
	}

	@Inject(method = "stop", at = @At("HEAD"))
	private void onClose(CallbackInfo ci) {
		if (TitansClient.INSTANCE != null) {
			TitansClient.INSTANCE.shutdown();
		}
	}
}
