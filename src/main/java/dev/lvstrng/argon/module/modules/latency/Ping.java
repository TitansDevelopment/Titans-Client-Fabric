package dev.lvstrng.argon.module.modules.latency;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.PacketReceiveListener.PacketReceiveEvent;
import dev.lvstrng.argon.event.events.PacketSendListener.PacketSendEvent;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.PacketBypass;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;

import java.util.Comparator;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.StreamSupport;

public final class Ping extends Module {

    private final MinMaxSetting incomingPing = new MinMaxSetting(EncryptedString.of("IncomingPing"), 0, 2000, 10, 100, 200);
    private final MinMaxSetting outgoingPing = new MinMaxSetting(EncryptedString.of("OutgoingPing"), 0, 2000, 10, 100, 200);

    private final BooleanSetting combatMode = new BooleanSetting(EncryptedString.of("CombatMode"), false);
    private final NumberSetting resetDistance = new NumberSetting(EncryptedString.of("ResetAtDistance"), 3.0f, 6.0f, 3.05f, 0.05f);

    private final ConcurrentLinkedQueue<DelayedPacket> incomingQueue = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<DelayedPacket> outgoingQueue = new ConcurrentLinkedQueue<>();

    private Thread dispatchThread;

    public Ping() {
        super(EncryptedString.of("Ping"),
                EncryptedString.of("Artificially increases your network latency"),
                -1,
                Category.LATENCY);
        addSettings(incomingPing, outgoingPing, combatMode, resetDistance);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        startDispatchThread();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        flushAll();
        if (dispatchThread != null) {
            dispatchThread.interrupt();
            dispatchThread = null;
        }
    }

    private void startDispatchThread() {
        dispatchThread = new Thread(() -> {
            PacketBypass.IGNORE.set(true); // Bypass packet events for this thread
            while (!Thread.interrupted()) {
                long now = System.currentTimeMillis();
                
                // Process Outgoing
                while (!outgoingQueue.isEmpty() && outgoingQueue.peek().executeTime <= now) {
                    DelayedPacket p = outgoingQueue.poll();
                    if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
                        mc.getNetworkHandler().getConnection().send(p.packet, null);
                    }
                }

                // Process Incoming
                while (!incomingQueue.isEmpty() && incomingQueue.peek().executeTime <= now) {
                    DelayedPacket p = incomingQueue.poll();
                    if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
                        // We must process incoming packets on the main thread to avoid concurrency issues with the client world
                        mc.execute(() -> {
                            PacketBypass.IGNORE.set(true);
                            try {
                                ((Packet<net.minecraft.network.listener.PacketListener>) p.packet).apply(mc.getNetworkHandler());
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                PacketBypass.IGNORE.set(false);
                            }
                        });
                    }
                }

                try {
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        dispatchThread.setDaemon(true);
        dispatchThread.setName("Argon-Ping-Dispatcher");
        dispatchThread.start();
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (combatMode.getValue()) {
            PlayerEntity target = StreamSupport.stream(mc.world.getPlayers().spliterator(), false)
                    .filter(p -> p != mc.player && p.isAlive())
                    .min(Comparator.comparingDouble(p -> mc.player.distanceTo(p)))
                    .orElse(null);

            if (target != null && mc.player.distanceTo(target) <= resetDistance.getValueFloat()) {
                flushOutgoing();
            }
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;
        event.cancel();
        long delay = incomingPing.getRandomValueInt();
        incomingQueue.add(new DelayedPacket(event.getPacket(), System.currentTimeMillis() + delay));
    }

    @Subscribe
    public void onPacketSend(PacketSendEvent event) {
        if (mc.player == null) return;
        event.cancel();
        long delay = outgoingPing.getRandomValueInt();
        outgoingQueue.add(new DelayedPacket(event.getPacket(), System.currentTimeMillis() + delay));
    }

    private void flushAll() {
        flushOutgoing();
        flushIncoming();
    }

    private void flushOutgoing() {
        if (mc.getNetworkHandler() == null) return;
        PacketBypass.IGNORE.set(true);
        while (!outgoingQueue.isEmpty()) {
            mc.getNetworkHandler().getConnection().send(outgoingQueue.poll().packet, null);
        }
        PacketBypass.IGNORE.set(false);
    }

    private void flushIncoming() {
        if (mc.getNetworkHandler() == null) return;
        PacketBypass.IGNORE.set(true);
        while (!incomingQueue.isEmpty()) {
            Packet<?> packet = incomingQueue.poll().packet;
            try {
                ((Packet<net.minecraft.network.listener.PacketListener>) packet).apply(mc.getNetworkHandler());
            } catch (Exception ignored) {}
        }
        PacketBypass.IGNORE.set(false);
    }

    private static class DelayedPacket {
        public final Packet<?> packet;
        public final long executeTime;

        public DelayedPacket(Packet<?> packet, long executeTime) {
            this.packet = packet;
            this.executeTime = executeTime;
        }
    }
}
