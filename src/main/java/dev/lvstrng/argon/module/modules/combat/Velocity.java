package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.PacketReceiveEvent;
import dev.lvstrng.argon.mixin.EntityVelocityUpdateS2CPacketAccessor;
import dev.lvstrng.argon.mixin.ExplosionS2CPacketAccessor;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

public final class Velocity extends Module {
    
    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Basic, Mode.class);

    private final NumberSetting horizontal = new NumberSetting(EncryptedString.of("Horizontal (%)"), -100, 100, 0, 1)
            .setDescription(EncryptedString.of("Horizontal knockback multiplier (used in Basic/Reverse)"));
    private final NumberSetting vertical = new NumberSetting(EncryptedString.of("Vertical (%)"), -100, 100, 0, 1)
            .setDescription(EncryptedString.of("Vertical knockback multiplier (used in Basic/Reverse)"));

    public enum Mode {
        Basic, Legit, PushGround, Reverse
    }

    public Velocity() {
        super(EncryptedString.of("Velocity"),
                EncryptedString.of("Advanced knockback modifier with anti-cheat bypasses"),
                -1,
                Category.COMBAT);
        addSettings(mode, horizontal, vertical);
    }

    @Subscribe
    public void onPacketReceive(PacketReceiveEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket packet) {
            EntityVelocityUpdateS2CPacketAccessor accessor = (EntityVelocityUpdateS2CPacketAccessor) packet;
            if (accessor.getId() == mc.player.getId()) {
                handleVelocity(
                        accessor,
                        accessor.getVelocityX(), accessor.getVelocityY(), accessor.getVelocityZ(), event
                );
            }
        } else if (event.getPacket() instanceof ExplosionS2CPacket packet) {
            ExplosionS2CPacketAccessor accessor = (ExplosionS2CPacketAccessor) (Object) packet;
            handleExplosion(
                    accessor,
                    accessor.getPlayerVelocityX(), accessor.getPlayerVelocityY(), accessor.getPlayerVelocityZ(), event
            );
        }
    }

    private void handleVelocity(EntityVelocityUpdateS2CPacketAccessor packet, int vX, int vY, int vZ, PacketReceiveEvent event) {
        switch (mode.getValue()) {
            case Basic -> {
                if (horizontal.getValueFloat() == 0 && vertical.getValueFloat() == 0) {
                    event.cancel();
                    return;
                }
                packet.setVelocityX((int) (vX * (horizontal.getValueFloat() / 100f)));
                packet.setVelocityY((int) (vY * (vertical.getValueFloat() / 100f)));
                packet.setVelocityZ((int) (vZ * (horizontal.getValueFloat() / 100f)));
            }
            case Legit -> {
                // If the player takes knockback, forcefully jump to simulate a legit hit reaction
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                // Allow full vanilla velocity
            }
            case PushGround -> {
                // Zero vertical knockback, but applies full horizontal knockback
                packet.setVelocityY(0);
            }
            case Reverse -> {
                // Pulls the player towards the attacker by using negative values
                packet.setVelocityX((int) (vX * (horizontal.getValueFloat() / 100f)));
                packet.setVelocityY((int) (vY * (vertical.getValueFloat() / 100f)));
                packet.setVelocityZ((int) (vZ * (horizontal.getValueFloat() / 100f)));
            }
        }
    }

    private void handleExplosion(ExplosionS2CPacketAccessor packet, float vX, float vY, float vZ, PacketReceiveEvent event) {
        switch (mode.getValue()) {
            case Basic -> {
                if (horizontal.getValueFloat() == 0 && vertical.getValueFloat() == 0) {
                    packet.setPlayerVelocityX(0);
                    packet.setPlayerVelocityY(0);
                    packet.setPlayerVelocityZ(0);
                    return;
                }
                packet.setPlayerVelocityX(vX * (horizontal.getValueFloat() / 100f));
                packet.setPlayerVelocityY(vY * (vertical.getValueFloat() / 100f));
                packet.setPlayerVelocityZ(vZ * (horizontal.getValueFloat() / 100f));
            }
            case Legit -> {
                if (mc.player.isOnGround()) mc.player.jump();
            }
            case PushGround -> {
                packet.setPlayerVelocityY(0);
            }
            case Reverse -> {
                packet.setPlayerVelocityX(vX * (horizontal.getValueFloat() / 100f));
                packet.setPlayerVelocityY(vY * (vertical.getValueFloat() / 100f));
                packet.setPlayerVelocityZ(vZ * (horizontal.getValueFloat() / 100f));
            }
        }
    }
}
