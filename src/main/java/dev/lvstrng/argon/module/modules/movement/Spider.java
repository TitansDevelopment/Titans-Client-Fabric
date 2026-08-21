package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

public final class Spider extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Jump, Mode.class);
    private final NumberSetting timer = new NumberSetting(EncryptedString.of("Timer"), 0.1f, 2.0f, 1.0f, 0.05f);

    // Motion Mode
    private final NumberSetting customMotion = new NumberSetting(EncryptedString.of("CustomMotion"), 0.0f, 2.0f, 0.3f, 0.01f);
    private final NumberSetting tickDelay = new NumberSetting(EncryptedString.of("TickDelay"), 0.0f, 20.0f, 0.0f, 1.0f);

    // Jump Mode
    private final NumberSetting motionToJump = new NumberSetting(EncryptedString.of("MotionToJump"), -0.42f, 0.42f, -0.2f, 0.01f);
    private final BooleanSetting customMotionAtJump = new BooleanSetting(EncryptedString.of("CustomMotionAtJump"), false);
    private final NumberSetting jumpMotion = new NumberSetting(EncryptedString.of("JumpMotion"), 0.0f, 2.0f, 0.42f, 0.01f);
    private final BooleanSetting groundPacket = new BooleanSetting(EncryptedString.of("GroundPacket"), false);

    // Position Mode
    private final NumberSetting speed = new NumberSetting(EncryptedString.of("Speed"), 0.2f, 2.0f, 0.4f, 0.01f);

    private int delayTicks = 0;
    private int verusTicks = 0;

    public enum Mode {
        Motion, Jump, Position, Verus
    }

    public Spider() {
        super(EncryptedString.of("Spider"),
                EncryptedString.of("Climbs walls like a spider"),
                -1,
                Category.MOVEMENT);
        addSettings(mode, timer, customMotion, tickDelay, motionToJump, customMotionAtJump, jumpMotion, groundPacket, speed);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mc.player.horizontalCollision && !mc.player.isHoldingOntoLadder() && !mc.player.isTouchingWater() && !mc.player.isInLava()) {
            // Apply Timer (placeholder for Timer integration, or just run logic multiple times)
            
            switch (mode.getValue()) {
                case Motion -> {
                    if (delayTicks >= tickDelay.getValueInt()) {
                        mc.player.setVelocity(mc.player.getVelocity().x, customMotion.getValueFloat(), mc.player.getVelocity().z);
                        delayTicks = 0;
                    } else {
                        delayTicks++;
                    }
                }
                case Jump -> {
                    if (mc.player.getVelocity().y < motionToJump.getValueFloat()) {
                        if (customMotionAtJump.getValue()) {
                            mc.player.setVelocity(mc.player.getVelocity().x, jumpMotion.getValueFloat(), mc.player.getVelocity().z);
                        } else {
                            mc.player.jump();
                        }
                        if (groundPacket.getValue() && mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
                        }
                    }
                }
                case Position -> {
                    if (delayTicks >= tickDelay.getValueInt()) {
                        mc.player.setPosition(mc.player.getX(), mc.player.getY() + speed.getValueFloat(), mc.player.getZ());
                        if (mc.getNetworkHandler() != null) {
                            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, false));
                        }
                        delayTicks = 0;
                    } else {
                        delayTicks++;
                    }
                }
                case Verus -> {
                    if (verusTicks % 4 != 3) { // Skips every 4th tick (0, 1, 2 applied, 3 skipped)
                        mc.player.setVelocity(mc.player.getVelocity().x, 0.5, mc.player.getVelocity().z);
                    }
                    verusTicks++;
                }
            }
        } else {
            delayTicks = 0;
            verusTicks = 0;
        }
    }
}
