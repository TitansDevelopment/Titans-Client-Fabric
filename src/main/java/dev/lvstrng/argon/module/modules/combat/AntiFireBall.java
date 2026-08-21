package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.MathUtils;
import dev.lvstrng.argon.utils.RotationUtils;
import dev.lvstrng.argon.utils.TimerUtils;
import dev.lvstrng.argon.utils.WorldUtils;
import dev.lvstrng.argon.utils.rotation.Rotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.entity.projectile.FireballEntity;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class AntiFireBall extends Module {

    private final BooleanSetting noRotate = new BooleanSetting(EncryptedString.of("NoRotate"), true);
    private final NumberSetting preAimRange = new NumberSetting(EncryptedString.of("PreAimRange"), 0.0f, 15.0f, 4.0f, 0.5f);
    private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay"), 0, 400, 60, 10);
    private final NumberSetting range = new NumberSetting(EncryptedString.of("Range"), 0.0f, 6.0f, 4.0f, 0.1f);
    private final BooleanSetting slowDown = new BooleanSetting(EncryptedString.of("SlowDown"), true);
    private final NumberSetting ticksExisted = new NumberSetting(EncryptedString.of("TicksExisted"), 0, 20, 10, 1);
    private final BooleanSetting notWhileDigging = new BooleanSetting(EncryptedString.of("NotWhileDigging"), false);

    private final TimerUtils timer = new TimerUtils();

    public AntiFireBall() {
        super(EncryptedString.of("AntiFireBall"),
                EncryptedString.of("Automatically detects and deflects incoming fireballs"),
                -1,
                Category.COMBAT);
        addSettings(noRotate, preAimRange, delay, range, slowDown, ticksExisted, notWhileDigging);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        // Optionally pause when KillAura/Scaffold is active
        // (Assuming KillAura is active or Scaffold is active, but we can do a simple check for digging)
        if (notWhileDigging.getValue() && mc.interactionManager != null && mc.interactionManager.isBreakingBlock()) {
            return;
        }

        Entity target = findFireball();
        if (target != null) {
            double dist = mc.player.distanceTo(target);
            double currentRange = mc.player.canSee(target) ? range.getValueFloat() : Math.min(3.0, range.getValueFloat());

            if (!noRotate.getValue()) {
                if (dist <= preAimRange.getValueFloat()) {
                    aimAtTarget(target);
                    // Check if looking at it
                    Rotation rotToTarget = RotationUtils.getDirection(target, RotationUtils.getEyesPos(mc.player));
                    double angleDiff = RotationUtils.getAngleToRotation(rotToTarget);
                    
                    if (dist <= currentRange && angleDiff < 15.0) {
                        deflect(target);
                    }
                }
            } else {
                if (dist <= currentRange) {
                    deflect(target);
                }
            }
        }
    }

    private Entity findFireball() {
        List<Entity> validFireballs = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof ExplosiveProjectileEntity || e.getClass().getSimpleName().contains("Fireball"))
                .filter(e -> e.age >= ticksExisted.getValueInt())
                .filter(e -> mc.player.distanceTo(e) <= Math.max(range.getValueFloat(), preAimRange.getValueFloat()))
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .collect(Collectors.toList());

        return validFireballs.isEmpty() ? null : validFireballs.get(0);
    }

    private void deflect(Entity fireball) {
        float delayMs = delay.getValueInt();
        if (slowDown.getValue()) {
            delayMs += MathUtils.randomFloat(10, 50); // Artificial slowdown
        }

        if (timer.delay(delayMs)) {
            WorldUtils.hitEntity(fireball, true);
            timer.reset();
        }
    }

    private void aimAtTarget(Entity target) {
        Rotation targetRot = RotationUtils.getDirection(target, RotationUtils.getEyesPos(mc.player));
        Rotation currentRot = new Rotation(mc.player.getYaw(), mc.player.getPitch());

        float speed = 50.0f; // Quick rotation
        Rotation smoothRot = RotationUtils.getSmoothRotation(currentRot, targetRot, speed);

        mc.player.setYaw((float) smoothRot.yaw());
        mc.player.setPitch((float) smoothRot.pitch());
    }
}
