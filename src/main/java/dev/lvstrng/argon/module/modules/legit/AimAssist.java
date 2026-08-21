package dev.lvstrng.argon.module.modules.legit;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.MathUtils;
import dev.lvstrng.argon.utils.RotationUtils;
import dev.lvstrng.argon.utils.rotation.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Comparator;
import java.util.stream.StreamSupport;

public final class AimAssist extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Stable, Mode.class);
    
    // Multipliers
    private final NumberSetting ownYawMul = new NumberSetting(EncryptedString.of("Own Yaw Mul"), 0.0f, 1.0f, 1.0f, 0.05f);
    private final NumberSetting ownPitchMul = new NumberSetting(EncryptedString.of("Own Pitch Mul"), 0.0f, 1.0f, 1.0f, 0.05f);
    
    // Auto Aim Speeds
    private final MinMaxSetting hSpeed = new MinMaxSetting(EncryptedString.of("Horizontal Speed"), 0, 15, 1, 4, 6);
    private final MinMaxSetting vSpeed = new MinMaxSetting(EncryptedString.of("Vertical Speed"), 0, 15, 1, 4, 6);

    // Deadzones
    private final NumberSetting noRotHorizontalFOV = new NumberSetting(EncryptedString.of("NoRot Horiz FOV"), 0.0f, 15.0f, 5.0f, 0.5f);
    private final NumberSetting noRotVerticalFOV = new NumberSetting(EncryptedString.of("NoRot Vert FOV"), 0.0f, 15.0f, 5.0f, 0.5f);

    private final NumberSetting preAimRange = new NumberSetting(EncryptedString.of("PreAimRange"), 0.0f, 10.0f, 5.0f, 0.1f);
    private final NumberSetting fov = new NumberSetting(EncryptedString.of("FOV"), 0.0f, 180.0f, 90.0f, 1.0f);
    private final BooleanSetting click = new BooleanSetting(EncryptedString.of("Click"), true);

    private float prevYaw = 0;
    private float prevPitch = 0;
    private boolean tracking = false;

    public enum Mode {
        Stable, Experimental
    }

    public AimAssist() {
        super(EncryptedString.of("AimAssist"),
                EncryptedString.of("Subtly guides your crosshair toward nearby enemies"),
                -1,
                Category.LEGIT);
        addSettings(mode, ownYawMul, ownPitchMul, hSpeed, vSpeed, noRotHorizontalFOV, noRotVerticalFOV, preAimRange, fov, click);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.player != null) {
            prevYaw = mc.player.getYaw();
            prevPitch = mc.player.getPitch();
        }
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.END || mc.player == null) return;
        
        if (click.getValue() && !mc.options.attackKey.isPressed()) {
            prevYaw = mc.player.getYaw();
            prevPitch = mc.player.getPitch();
            return;
        }

        Entity target = findTarget();
        if (target != null) {
            // Apply custom mouse multiplier logic to user input
            float currentYaw = mc.player.getYaw();
            float currentPitch = mc.player.getPitch();
            
            float deltaYaw = MathHelper.wrapDegrees(currentYaw - prevYaw);
            float deltaPitch = currentPitch - prevPitch;
            
            float modDeltaYaw = deltaYaw * ownYawMul.getValueFloat();
            float modDeltaPitch = deltaPitch * ownPitchMul.getValueFloat();
            
            // Auto aim assist
            Rotation targetRot = RotationUtils.getDirection(target, RotationUtils.getEyesPos(mc.player));
            float angleYaw = MathHelper.wrapDegrees((float)targetRot.yaw() - prevYaw);
            float anglePitch = (float)targetRot.pitch() - prevPitch;
            
            if (Math.abs(angleYaw) > noRotHorizontalFOV.getValueFloat()) {
                float assistYaw = hSpeed.getRandomValueFloat() / 10.0f;
                modDeltaYaw += Math.signum(angleYaw) * Math.min(Math.abs(angleYaw), assistYaw);
            }
            
            if (Math.abs(anglePitch) > noRotVerticalFOV.getValueFloat()) {
                float assistPitch = vSpeed.getRandomValueFloat() / 10.0f;
                modDeltaPitch += Math.signum(anglePitch) * Math.min(Math.abs(anglePitch), assistPitch);
            }
            
            mc.player.setYaw(prevYaw + modDeltaYaw);
            mc.player.setPitch(MathHelper.clamp(prevPitch + modDeltaPitch, -90f, 90f));
        }
        
        prevYaw = mc.player.getYaw();
        prevPitch = mc.player.getPitch();
    }

    private Entity findTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e != mc.player && e.isAlive() && e instanceof LivingEntity)
                .filter(e -> mc.player.distanceTo(e) <= preAimRange.getValueFloat())
                .filter(this::isInFov)
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
    }

    private boolean isInFov(Entity entity) {
        Rotation rot = RotationUtils.getDirection(entity, RotationUtils.getEyesPos(mc.player));
        float yawDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - (float)rot.yaw()));
        return yawDiff <= fov.getValueFloat() / 2.0f;
    }
}
