package dev.lvstrng.argon.mixin;

import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.events.PacketReceiveEvent;
import dev.lvstrng.argon.event.events.PacketSendEvent;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(ClientConnection.class)
public class ClientConnectionMixin {

	@Inject(method = "handlePacket", at = @At("HEAD"), cancellable = true)
	private static <T extends PacketListener> void onPacketReceive(Packet<T> packet, PacketListener listener, CallbackInfo ci) {
		if (dev.lvstrng.argon.utils.PacketBypass.IGNORE.get()) return;
		
		PacketReceiveEvent event = new PacketReceiveEvent(packet);

		EventBus.post(event);
		
		dev.lvstrng.argon.event.events.PacketReceiveListener.PacketReceiveEvent oldEvent = new dev.lvstrng.argon.event.events.PacketReceiveListener.PacketReceiveEvent(packet);
		dev.lvstrng.argon.event.EventManager.fire(oldEvent);
		
		if (event.isCancelled() || oldEvent.isCancelled()) ci.cancel();
	}

	@Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
	private void onPacketSend(Packet<?> packet, CallbackInfo ci) {
		if (dev.lvstrng.argon.utils.PacketBypass.IGNORE.get()) return;

		PacketSendEvent event = new PacketSendEvent(packet);

		EventBus.post(event);
		
		dev.lvstrng.argon.event.events.PacketSendListener.PacketSendEvent oldEvent = new dev.lvstrng.argon.event.events.PacketSendListener.PacketSendEvent(packet);
		dev.lvstrng.argon.event.EventManager.fire(oldEvent);
		
		if (event.isCancelled() || oldEvent.isCancelled()) ci.cancel();
	}
}
