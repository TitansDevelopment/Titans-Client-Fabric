package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.RotationUtils;
import dev.lvstrng.argon.utils.rotation.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import dev.lvstrng.argon.utils.MouseSimulation;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class BowAimbot extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Old, Mode.class);
    private final NumberSetting fovYaw = new NumberSetting(EncryptedString.of("FovYaw"), 0.0f, 180.0f, 90.0f, 1.0f);
    private final NumberSetting fovPitch = new NumberSetting(EncryptedString.of("FovPitch"), 0.0f, 180.0f, 90.0f, 1.0f);
    private final BooleanSetting autoShoot = new BooleanSetting(EncryptedString.of("AutoShoot"), true);
    
    private final NumberSetting yawSpeed = new NumberSetting(EncryptedString.of("YawSpeed"), 0.0f, 180.0f, 20.0f, 1.0f);
    private final NumberSetting pitchSpeed = new NumberSetting(EncryptedString.of("PitchSpeed"), 0.0f, 180.0f, 20.0f, 1.0f);

    public enum Mode {
        Old, New
    }

    public BowAimbot() {
        super(EncryptedString.of("BowAimbot"),
                EncryptedString.of("Automatically aims and shoots bows with trajectory prediction"),
                -1,
                Category.COMBAT);
        addSettings(mode, fovYaw, fovPitch, autoShoot, yawSpeed, pitchSpeed);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (mc.player.getMainHandStack().getItem() != Items.BOW || !mc.player.isUsingItem()) return;

        Entity target = findTarget();
        if (target != null) {
            aimAt(target);
            
            // Auto shoot when fully charged (20 ticks = 1 sec)
            if (autoShoot.getValue() && mc.player.getItemUseTime() >= 20) {
                // Check if we are aiming correctly
                Rotation rotToTarget = getBowRotation(target);
                double yawDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - rotToTarget.yaw()));
                double pitchDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getPitch() - rotToTarget.pitch()));
                
                if (yawDiff < 5.0 && pitchDiff < 5.0) {
                    MouseSimulation.mouseRelease(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
                }
            }
        }
    }

    private void aimAt(Entity target) {
        Rotation targetRot = getBowRotation(target);
        Rotation currentRot = new Rotation(mc.player.getYaw(), mc.player.getPitch());
        
        float yS = yawSpeed.getValueFloat();
        float pS = pitchSpeed.getValueFloat();
        
        mc.player.setYaw(MathHelper.lerpAngleDegrees(yS / 180f, (float)currentRot.yaw(), (float)targetRot.yaw()));
        mc.player.setPitch(MathHelper.lerpAngleDegrees(pS / 180f, (float)currentRot.pitch(), (float)targetRot.pitch()));
    }

    private Rotation getBowRotation(Entity target) {
        if (mode.getValue() == Mode.Old) {
            // Heuristic prediction
            double distance = mc.player.distanceTo(target);
            double pitchOffset = distance * 0.15; // Rough heuristic
            
            // Movement prediction
            Vec3d vel = target.getVelocity();
            double timeToHit = distance / 3.0; // 3 blocks per tick bow velocity
            Vec3d targetPosVec = new Vec3d(target.getX(), target.getY(), target.getZ());
            Vec3d predictedPos = targetPosVec.add(vel.multiply(timeToHit));
            
            // Aim at target's eye level or body
            // Here we just aim slightly above feet
            // A more advanced approach would predict the arc
            
            // For simple aimbot, aim at center
            Vec3d targetPos = targetPosVec.add(0, target.getHeight() / 2.0, 0);
            Vec3d playerPos = RotationUtils.getEyesPos(mc.player);
            
            double dx = targetPos.x - playerPos.x;
            double dy = targetPos.y - playerPos.y;
            double dz = targetPos.z - playerPos.z;
            
            Rotation baseRot = RotationUtils.getDirection(target, RotationUtils.getEyesPos(mc.player));
            return new Rotation(baseRot.yaw(), baseRot.pitch() - pitchOffset);
        } else {
            // New iterative simulation approach
            double distance = mc.player.distanceTo(target);
            Vec3d targetPos = new Vec3d(target.getX(), target.getY(), target.getZ()).add(0, target.getHeight() / 2.0, 0);
            Vec3d playerPos = RotationUtils.getEyesPos(mc.player);
            
            double dx = targetPos.x - playerPos.x;
            double dy = targetPos.y - playerPos.y;
            double dz = targetPos.z - playerPos.z;
            
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            
            float velocity = 3.0f; // Max bow charge velocity
            double gravity = 0.05; // Gravity per tick
            
            // Physics formula for projectile trajectory angle
            double v2 = velocity * velocity;
            double v4 = v2 * v2;
            double root = v4 - gravity * (gravity * horizDist * horizDist + 2 * dy * v2);
            
            if (root < 0) {
                // Target out of range, just aim up 45 degrees
                Rotation base = RotationUtils.getDirection(target, playerPos);
                return new Rotation(base.yaw(), -45.0);
            }
            
            double pitchAngle = Math.atan((v2 - Math.sqrt(root)) / (gravity * horizDist));
            
            // Calculate Yaw with simple movement prediction
            Vec3d vel = target.getVelocity();
            double timeToHit = horizDist / (velocity * Math.cos(pitchAngle));
            Vec3d predictedPos = targetPos.add(vel.multiply(timeToHit));
            
            double dxPred = predictedPos.x - playerPos.x;
            double dzPred = predictedPos.z - playerPos.z;
            
            double yawAngle = Math.toDegrees(Math.atan2(dzPred, dxPred)) - 90.0;
            
            return new Rotation(yawAngle, -Math.toDegrees(pitchAngle));
        }
    }

    private Entity findTarget() {
        List<Entity> validTargets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e != mc.player && e.isAlive() && e instanceof LivingEntity)
                .filter(e -> !Teams.isTeammate(e))
                .filter(this::isInFov)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        return validTargets.isEmpty() ? null : validTargets.get(0);
    }

    private boolean isInFov(Entity entity) {
        Rotation rotToTarget = RotationUtils.getDirection(entity, RotationUtils.getEyesPos(mc.player));
        double yawDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getYaw() - rotToTarget.yaw()));
        double pitchDiff = Math.abs(MathHelper.wrapDegrees(mc.player.getPitch() - rotToTarget.pitch()));
        
        return yawDiff <= fovYaw.getValueFloat() / 2.0 && pitchDiff <= fovPitch.getValueFloat() / 2.0;
    }
}
