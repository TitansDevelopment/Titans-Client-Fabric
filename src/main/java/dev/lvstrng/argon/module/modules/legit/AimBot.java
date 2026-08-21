package dev.lvstrng.argon.module.modules.legit;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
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

public final class AimBot extends Module {

    private final NumberSetting preAimRange = new NumberSetting(EncryptedString.of("PreAimRange"), 0.0f, 10.0f, 5.0f, 0.1f);
    private final MinMaxSetting yawSpeed = new MinMaxSetting(EncryptedString.of("Yaw Speed"), 0, 180, 1, 30, 50);
    private final MinMaxSetting pitchSpeed = new MinMaxSetting(EncryptedString.of("Pitch Speed"), 0, 180, 1, 30, 50);
    
    private final NumberSetting fovYaw = new NumberSetting(EncryptedString.of("YawFov"), 0.0f, 180.0f, 45.0f, 1.0f);
    private final NumberSetting fovPitch = new NumberSetting(EncryptedString.of("PitchFov"), 0.0f, 180.0f, 26.0f, 1.0f);
    
    private final BooleanSetting click = new BooleanSetting(EncryptedString.of("Click"), true);
    private final BooleanSetting selectThroughWalls = new BooleanSetting(EncryptedString.of("SelectTargetThroughWalls"), true);

    public AimBot() {
        super(EncryptedString.of("AimBot"),
                EncryptedString.of("Advanced legit aimbot with randomized smoothing"),
                -1,
                Category.LEGIT);
        addSettings(preAimRange, yawSpeed, pitchSpeed, fovYaw, fovPitch, click, selectThroughWalls);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;
        
        if (click.getValue() && !mc.options.attackKey.isPressed()) return;

        Entity target = findTarget();
        if (target != null) {
            Rotation targetRot = RotationUtils.getDirection(target, RotationUtils.getEyesPos(mc.player));
            
            float ySpeed = yawSpeed.getRandomValueFloat() / 10.0f;
            float pSpeed = pitchSpeed.getRandomValueFloat() / 10.0f;
            
            float currentYaw = mc.player.getYaw();
            float currentPitch = mc.player.getPitch();
            
            float newYaw = MathHelper.lerpAngleDegrees(ySpeed / 180f, currentYaw, (float)targetRot.yaw());
            float newPitch = MathHelper.lerpAngleDegrees(pSpeed / 180f, currentPitch, (float)targetRot.pitch());
            
            mc.player.setYaw(newYaw);
            mc.player.setPitch(newPitch);
        }
    }

    private Entity findTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e != mc.player && e.isAlive() && e instanceof LivingEntity)
                .filter(e -> mc.player.distanceTo(e) <= preAimRange.getValueFloat())
                .filter(this::isInFov)
                .filter(e -> selectThroughWalls.getValue() || mc.player.canSee(e))
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
    }

    private boolean isInFov(Entity entity) {
        Rotation rot = RotationUtils.getDirection(entity, RotationUtils.getEyesPos(mc.player));
        float yawDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - (float)rot.yaw()));
        float pitchDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getPitch() - (float)rot.pitch()));
        
        return yawDiff <= fovYaw.getValueFloat() / 2.0f && pitchDiff <= fovPitch.getValueFloat() / 2.0f;
    }
}
