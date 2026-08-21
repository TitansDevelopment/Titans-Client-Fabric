package dev.lvstrng.argon.module.modules.latency;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.PacketReceiveListener.PacketReceiveEvent;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.PacketBypass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;

import java.util.Comparator;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.StreamSupport;

public final class BackTrack extends Module {

    private final MinMaxSetting delay = new MinMaxSetting(EncryptedString.of("Delay (ms)"), 0, 5000, 10, 200, 250);
    private final MinMaxSetting maxRange = new MinMaxSetting(EncryptedString.of("MaxRange"), 3, 10, 1, 6, 6);
    private final NumberSetting threshold = new NumberSetting(EncryptedString.of("Threshold"), 0.0f, 0.2f, 0.125f, 0.005f);
    private final BooleanSetting stopOnHit = new BooleanSetting(EncryptedString.of("StopOnHit"), true);

    private final ConcurrentLinkedQueue<DelayedPacket> incomingQueue = new ConcurrentLinkedQueue<>();
    private Thread dispatchThread;

    public BackTrack() {
        super(EncryptedString.of("BackTrack"),
                EncryptedString.of("Delays target position updates so you can hit them in the past"),
                -1,
                Category.LATENCY);
        addSettings(delay, maxRange, threshold, stopOnHit);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        startDispatchThread();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        flushIncoming();
        if (dispatchThread != null) {
            dispatchThread.interrupt();
            dispatchThread = null;
        }
    }

    private void startDispatchThread() {
        dispatchThread = new Thread(() -> {
            PacketBypass.IGNORE.set(true);
            while (!Thread.interrupted()) {
                long now = System.currentTimeMillis();
                
                while (!incomingQueue.isEmpty() && incomingQueue.peek().executeTime <= now) {
                    DelayedPacket p = incomingQueue.poll();
                    if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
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
        dispatchThread.setName("Argon-BackTrack-Dispatcher");
        dispatchThread.start();
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;
        
        Entity target = findTarget();
        if (target != null && mc.player.distanceTo(target) > maxRange.getRandomValueFloat()) {
            flushIncoming();
        }
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;
        Packet<?> packet = event.getPacket();

        // Delay entity position updates
        if (packet instanceof EntityPositionS2CPacket || packet instanceof EntityS2CPacket) {
            // Find target we are fighting
            Entity target = findTarget();
            if (target != null) {
                int entityId = -1;
                if (packet instanceof EntityPositionS2CPacket p) entityId = ((dev.lvstrng.argon.mixin.EntityPositionS2CPacketAccessor) (Object) p).getId();
                else if (packet instanceof EntityS2CPacket p) entityId = p.getEntity(mc.world) != null ? p.getEntity(mc.world).getId() : -1;

                if (entityId == target.getId()) {
                    long delayTime = delay.getRandomValueInt();
                    incomingQueue.add(new DelayedPacket(packet, System.currentTimeMillis() + delayTime));
                    event.cancel();
                }
            }
        }
    }
    
    private Entity findTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e != mc.player && e.isAlive() && e instanceof LivingEntity)
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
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
