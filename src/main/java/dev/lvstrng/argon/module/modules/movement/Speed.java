package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Speed extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.VBhop, Mode.class);
    
    // Global
    private final BooleanSetting correctMovement = new BooleanSetting(EncryptedString.of("CorrectMovement"), true);
    private final BooleanSetting notWhileInCobweb = new BooleanSetting(EncryptedString.of("NotWhileInCobweb"), true);
    private final BooleanSetting notWhileInWater = new BooleanSetting(EncryptedString.of("NotWhileInWater"), true);

    // Vanilla Mode
    private final NumberSetting speed = new NumberSetting(EncryptedString.of("Speed"), 0.0f, 10.0f, 1.0f, 0.05f);
    private final NumberSetting height = new NumberSetting(EncryptedString.of("Height"), 0.0f, 5.0f, 1.0f, 0.05f);
    private final BooleanSetting strafe = new BooleanSetting(EncryptedString.of("Strafe"), false);

    // Verus Mode
    private final BooleanSetting damageBoost = new BooleanSetting(EncryptedString.of("DamageBoost"), false);
    private final NumberSetting dmgSpeed = new NumberSetting(EncryptedString.of("DMGSpeed"), 0.0f, 2.0f, 1.0f, 0.05f);

    public enum Mode {
        VOnGround, VBhop, Matrix, Verus, Intave, Vulcan
    }

    public Speed() {
        super(EncryptedString.of("Speed"),
                EncryptedString.of("Increases your movement velocity"),
                -1,
                Category.MOVEMENT);
        addSettings(mode, correctMovement, notWhileInCobweb, notWhileInWater, speed, height, strafe, damageBoost, dmgSpeed);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (notWhileInWater.getValue() && mc.player.isTouchingWater()) return;
        // Approximate for cobweb
        if (notWhileInCobweb.getValue() && mc.player.isUsingItem()) return;
        
        boolean moving = mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
        if (!moving) return;

        float yaw = mc.player.getYaw();
        if (mc.player.forwardSpeed < 0) {
            yaw += 180;
        }
        float forward = 1.0f;
        if (mc.player.forwardSpeed < 0) {
            forward = -0.5f;
        } else if (mc.player.forwardSpeed > 0) {
            forward = 0.5f;
        }
        
        if (mc.player.sidewaysSpeed > 0) {
            yaw -= 90 * forward;
        } else if (mc.player.sidewaysSpeed < 0) {
            yaw += 90 * forward;
        }

        double yawRadians = Math.toRadians(yaw);
        double motX = -Math.sin(yawRadians);
        double motZ = Math.cos(yawRadians);

        switch (mode.getValue()) {
            case VOnGround -> {
                if (mc.player.isOnGround()) {
                    double baseSpeed = 0.2873 * speed.getValueFloat(); // approx vanilla sprint speed
                    mc.player.setVelocity(motX * baseSpeed, mc.player.getVelocity().y, motZ * baseSpeed);
                }
            }
            case VBhop -> {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                    double jumpSpeed = height.getValueFloat() * 0.42f;
                    mc.player.setVelocity(mc.player.getVelocity().x, jumpSpeed, mc.player.getVelocity().z);
                    double baseSpeed = 0.48 * speed.getValueFloat();
                    mc.player.setVelocity(motX * baseSpeed, mc.player.getVelocity().y, motZ * baseSpeed);
                } else if (strafe.getValue()) {
                    double baseSpeed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
                    mc.player.setVelocity(motX * baseSpeed, mc.player.getVelocity().y, motZ * baseSpeed);
                }
            }
            case Matrix -> {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                // Simplified matrix hop
                if (!mc.player.isOnGround() && mc.player.fallDistance > 0) {
                    double baseSpeed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
                    mc.player.setVelocity(motX * baseSpeed, mc.player.getVelocity().y, motZ * baseSpeed);
                }
            }
            case Verus -> {
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
                } else if (mc.player.age % 2 == 0) {
                    double baseSpeed = 0.33;
                    if (damageBoost.getValue() && mc.player.hurtTime > 0) {
                        baseSpeed *= dmgSpeed.getValueFloat();
                    }
                    mc.player.setVelocity(motX * baseSpeed, mc.player.getVelocity().y, motZ * baseSpeed);
                }
            }
            case Intave, Vulcan -> {
                // Simplified placeholders, usually requires exact friction and velocity manipulation
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
            }
        }
    }
}
