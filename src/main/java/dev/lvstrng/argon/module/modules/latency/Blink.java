package dev.lvstrng.argon.module.modules.latency;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.PacketReceiveListener.PacketReceiveEvent;
import dev.lvstrng.argon.event.events.PacketSendListener.PacketSendEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.PacketBypass;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.ArrayList;
import java.util.List;

public final class Blink extends Module {

    private final ModeSetting<Direction> direction = new ModeSetting<>(EncryptedString.of("PacketDirection"), Direction.OnlyOutgoing, Direction.class);
    private final NumberSetting autoDisable = new NumberSetting(EncryptedString.of("AutoDisable"), 0, 100, 0, 1);

    private final List<Packet<?>> incomingQueue = new ArrayList<>();
    private final List<Packet<?>> outgoingQueue = new ArrayList<>();
    private int movementPacketsQueued = 0;

    public enum Direction {
        OnlyIncoming, OnlyOutgoing, Both
    }

    public Blink() {
        super(EncryptedString.of("Blink"),
                EncryptedString.of("Freezes your packets, simulating a teleport upon release"),
                -1,
                Category.LATENCY);
        addSettings(direction, autoDisable);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        incomingQueue.clear();
        outgoingQueue.clear();
        movementPacketsQueued = 0;
    }

    @Override
    public void onDisable() {
        flushAll();
        super.onDisable();
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        
        Direction dir = direction.getValue();
        if (dir == Direction.OnlyIncoming || dir == Direction.Both) {
            incomingQueue.add(event.getPacket());
            event.cancel();
        }
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        
        Direction dir = direction.getValue();
        if (dir == Direction.OnlyOutgoing || dir == Direction.Both) {
            outgoingQueue.add(event.getPacket());
            event.cancel();

            if (event.getPacket() instanceof PlayerMoveC2SPacket) {
                movementPacketsQueued++;
                int max = autoDisable.getValueInt();
                if (max > 0 && movementPacketsQueued >= max) {
                    setEnabled(false); // Triggers onDisable() and flush
                }
            }
        }
    }

    private void flushAll() {
        if (mc.getNetworkHandler() == null) {
            incomingQueue.clear();
            outgoingQueue.clear();
            return;
        }

        PacketBypass.IGNORE.set(true);

        // Flush outgoing
        for (Packet<?> p : outgoingQueue) {
            mc.getNetworkHandler().getConnection().send(p, null);
        }
        outgoingQueue.clear();
        movementPacketsQueued = 0;

        // Flush incoming
        for (Packet<?> p : incomingQueue) {
            try {
                ((Packet<net.minecraft.network.listener.PacketListener>) p).apply(mc.getNetworkHandler());
            } catch (Exception ignored) {}
        }
        incomingQueue.clear();

        PacketBypass.IGNORE.set(false);
    }
}
