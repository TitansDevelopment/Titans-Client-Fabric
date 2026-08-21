package dev.lvstrng.argon.module.modules.combat;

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
import dev.lvstrng.argon.utils.TimerUtils;
import dev.lvstrng.argon.utils.WorldUtils;
import dev.lvstrng.argon.utils.rotation.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class KillAura extends Module {

    private final NumberSetting range = new NumberSetting(EncryptedString.of("Range"), 1.0f, 6.0f, 4.0f, 0.1f);
    private final MinMaxSetting cps = new MinMaxSetting(EncryptedString.of("CPS"), 1, 20, 1, 8, 12);
    private final NumberSetting fov = new NumberSetting(EncryptedString.of("FOV"), 10.0f, 360.0f, 360.0f, 10.0f);
    
    // Rotations
    private final NumberSetting rotationSpeed = new NumberSetting(EncryptedString.of("Aim Speed"), 10.0f, 180.0f, 90.0f, 5.0f);
    
    // Filters
    private final BooleanSetting targetPlayers = new BooleanSetting(EncryptedString.of("Target Players"), true);
    private final BooleanSetting targetMobs = new BooleanSetting(EncryptedString.of("Target Mobs"), false);
    private final BooleanSetting targetAnimals = new BooleanSetting(EncryptedString.of("Target Animals"), false);
    private final BooleanSetting targetInvisibles = new BooleanSetting(EncryptedString.of("Target Invisibles"), false);
    private final BooleanSetting onlyWeapons = new BooleanSetting(EncryptedString.of("Only Weapons"), true);

    private final TimerUtils timer = new TimerUtils();
    private float currentDelay = 100;
    private Entity currentTarget = null;

    public KillAura() {
        super(EncryptedString.of("KillAura"),
                EncryptedString.of("Automatically aims and attacks entities"),
                -1,
                Category.COMBAT);
        addSettings(range, cps, fov, rotationSpeed, targetPlayers, targetMobs, targetAnimals, targetInvisibles, onlyWeapons);
    }

    @Override
    public void onEnable() {
        randomizeDelay();
        currentTarget = null;
        super.onEnable();
    }

    public Entity getTarget() {
        return currentTarget;
    }

    private void randomizeDelay() {
        float cpsValue = cps.getRandomValueFloat();
        currentDelay = cpsValue <= 0 ? 1000 : (1000.0f / cpsValue);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (onlyWeapons.getValue() && !WorldUtils.isWeapon(mc.player.getMainHandStack())) {
            currentTarget = null;
            return;
        }

        findTarget();

        if (currentTarget != null) {
            aimAtTarget();
            
            if (timer.delay(currentDelay)) {
                // If the target is strictly in crosshair (since we aimed client-side), we can attack
                // Some bypasses require waiting until the crosshair is exactly on the entity.
                // For simplicity, we just attack the entity if it's within range.
                if (mc.player.distanceTo(currentTarget) <= range.getValueFloat()) {
                    WorldUtils.hitEntity(currentTarget, true);
                    randomizeDelay();
                    timer.reset();
                }
            }
        }
    }

    private void findTarget() {
        List<Entity> validTargets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(this::isValid)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        if (!validTargets.isEmpty()) {
            currentTarget = validTargets.get(0);
        } else {
            currentTarget = null;
        }
    }

    private boolean isValid(Entity entity) {
        if (entity == mc.player || !entity.isAlive() || !(entity instanceof LivingEntity)) return false;
        
        if (mc.player.distanceTo(entity) > range.getValueFloat()) return false;

        if (entity instanceof PlayerEntity player) {
            if (!targetPlayers.getValue()) return false;
            if (Teams.isTeammate(player)) return false;
        } else if (entity instanceof Monster) {
            if (!targetMobs.getValue()) return false;
        } else if (entity instanceof AnimalEntity) {
            if (!targetAnimals.getValue()) return false;
        } else {
            return false;
        }

        if (entity.isInvisible() && !targetInvisibles.getValue()) return false;

        // Check FOV
        Rotation rotToTarget = RotationUtils.getDirection(entity, RotationUtils.getEyesPos(mc.player));
        double angleDiff = RotationUtils.getAngleToRotation(rotToTarget);
        if (angleDiff > fov.getValueFloat() / 2.0f) {
            return false;
        }

        return true;
    }

    private void aimAtTarget() {
        if (currentTarget == null) return;

        // Target center
        Rotation targetRot = RotationUtils.getDirection(currentTarget, RotationUtils.getEyesPos(mc.player));
        Rotation currentRot = new Rotation(mc.player.getYaw(), mc.player.getPitch());
        
        float speed = rotationSpeed.getValueFloat();
        
        // If speed is high enough, snap instantly
        if (speed >= 180.0f) {
            mc.player.setYaw((float) targetRot.yaw());
            mc.player.setPitch((float) targetRot.pitch());
            return;
        }
        
        Rotation smoothRot = RotationUtils.getSmoothRotation(currentRot, targetRot, speed);
        
        // Add some noise for legit mode
        float noiseX = (MathUtils.randomFloat(-1f, 1f) * 2f);
        float noiseY = (MathUtils.randomFloat(-1f, 1f) * 2f);
        
        mc.player.setYaw((float) smoothRot.yaw() + noiseX);
        mc.player.setPitch(MathHelper.clamp((float) smoothRot.pitch() + noiseY, -90, 90));
    }
}
