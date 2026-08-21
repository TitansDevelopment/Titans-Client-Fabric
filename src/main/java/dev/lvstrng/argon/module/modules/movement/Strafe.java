package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Strafe extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Normal, Mode.class);
    private final NumberSetting percentage = new NumberSetting(EncryptedString.of("Percentage"), 0f, 100f, 100f, 1f);
    
    private final BooleanSetting strafeOnGround = new BooleanSetting(EncryptedString.of("StrafeOnGround"), false);
    private final BooleanSetting strafeOnAir = new BooleanSetting(EncryptedString.of("StrafeOnAir"), true);
    private final BooleanSetting backwardsStrafe = new BooleanSetting(EncryptedString.of("BackwardsStrafe"), true);

    public enum Mode {
        Normal, Matrix, Intave
    }

    public Strafe() {
        super(EncryptedString.of("Strafe"),
                EncryptedString.of("Allows you to change direction in mid-air rapidly"),
                -1,
                Category.MOVEMENT);
        addSettings(mode, percentage, strafeOnGround, strafeOnAir, backwardsStrafe);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        boolean moving = mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
        if (!moving) return;

        if (mc.player.forwardSpeed < 0 && !backwardsStrafe.getValue()) return;

        if (mc.player.isOnGround() && !strafeOnGround.getValue()) return;
        if (!mc.player.isOnGround() && !strafeOnAir.getValue()) return;

        if (mode.getValue() == Mode.Intave) {
            if (mc.player.isOnGround() || mc.player.hurtTime > 0 || mc.player.isOnFire() || mc.player.verticalCollision) {
                return;
            }
        }

        float yaw = mc.player.getYaw();
        float forward = mc.player.forwardSpeed;
        float strafeInput = mc.player.sidewaysSpeed;
        
        if (forward != 0.0F) {
            if (strafeInput > 0.0F) {
                yaw += (forward > 0.0F ? -45 : 45);
            } else if (strafeInput < 0.0F) {
                yaw += (forward > 0.0F ? 45 : -45);
            }
            strafeInput = 0.0F;
            if (forward > 0.0F) {
                forward = 1.0F;
            } else if (forward < 0.0F) {
                forward = -1.0F;
            }
        }

        double yawRadians = Math.toRadians(yaw + 90.0F);
        double motX = Math.cos(yawRadians);
        double motZ = Math.sin(yawRadians);

        double speed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
        
        double targetX = forward * speed * motX + strafeInput * speed * motZ;
        double targetZ = forward * speed * motZ - strafeInput * speed * motX;

        double perc = percentage.getValueFloat() / 100.0;
        if (mode.getValue() == Mode.Matrix) {
            perc = 1.0;
        }

        double newX = mc.player.getVelocity().x * (1.0 - perc) + targetX * perc;
        double newZ = mc.player.getVelocity().z * (1.0 - perc) + targetZ * perc;

        mc.player.setVelocity(newX, mc.player.getVelocity().y, newZ);
    }
}
