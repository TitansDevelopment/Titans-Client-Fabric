package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.ModuleManager;
import dev.lvstrng.argon.module.modules.combat.KillAura;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public final class TargetStrafe extends Module {

    private final ModeSetting<Condition> condition = new ModeSetting<>(EncryptedString.of("Condition"), Condition.Everytime, Condition.class);
    private final NumberSetting radius = new NumberSetting(EncryptedString.of("Radius"), 0.1f, 6.0f, 2.5f, 0.1f);
    private final BooleanSetting killAuraTarget = new BooleanSetting(EncryptedString.of("KillAuraTarget"), true);
    private final BooleanSetting autoStrafe = new BooleanSetting(EncryptedString.of("AutoStrafe"), true);
    private final BooleanSetting onlyWhileSpace = new BooleanSetting(EncryptedString.of("OnlyWhileSpace"), true);
    private final BooleanSetting thirdPersonMode = new BooleanSetting(EncryptedString.of("ThirdPersonMode"), false);

    private int direction = 1;
    private Perspective oldPerspective = Perspective.FIRST_PERSON;

    public enum Condition {
        Everytime, OnlyWhileFlyEnabled, OnlyWhileSpeedEnabled, OnlyWhileSpeedOrFlyEnabled
    }

    public TargetStrafe() {
        super(EncryptedString.of("TargetStrafe"),
                EncryptedString.of("Automatically orbits around your target"),
                -1,
                Category.MOVEMENT);
        addSettings(condition, radius, killAuraTarget, autoStrafe, onlyWhileSpace, thirdPersonMode);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (thirdPersonMode.getValue() && mc.options != null && mc.options.getPerspective() != oldPerspective) {
            mc.options.setPerspective(oldPerspective);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.options != null) {
            oldPerspective = mc.options.getPerspective();
        }
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (onlyWhileSpace.getValue() && !mc.options.jumpKey.isPressed()) {
            resetPerspective();
            return;
        }

        Speed speedModule = ModuleManager.getInstance().getModule(Speed.class);
        boolean speedEnabled = speedModule != null && speedModule.isEnabled();
        // Mock Fly
        boolean flyEnabled = false;

        boolean conditionMet = switch (condition.getValue()) {
            case Everytime -> true;
            case OnlyWhileFlyEnabled -> flyEnabled;
            case OnlyWhileSpeedEnabled -> speedEnabled;
            case OnlyWhileSpeedOrFlyEnabled -> speedEnabled || flyEnabled;
        };

        if (!conditionMet) {
            resetPerspective();
            return;
        }

        Entity target = null;
        if (killAuraTarget.getValue()) {
            KillAura killAura = ModuleManager.getInstance().getModule(KillAura.class);
            if (killAura != null && killAura.isEnabled()) {
                target = killAura.getTarget();
            }
        } else {
            // Find closest entity
            double closestDist = Double.MAX_VALUE;
            for (Entity entity : mc.world.getEntities()) {
                if (entity instanceof LivingEntity && entity != mc.player) {
                    double dist = mc.player.distanceTo(entity);
                    if (dist < 6.0 && dist < closestDist) {
                        closestDist = dist;
                        target = entity;
                    }
                }
            }
        }

        if (target == null) {
            resetPerspective();
            return;
        }

        if (thirdPersonMode.getValue() && mc.options.getPerspective() == Perspective.FIRST_PERSON) {
            oldPerspective = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }

        if (mc.player.horizontalCollision) {
            direction = -direction;
        }

        if (autoStrafe.getValue()) {
            double dist = mc.player.distanceTo(target);
            double speed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
            if (speed < 0.2) speed = 0.2873; // Force baseline speed for orbiting
            
            float targetYaw = getYawToEntity(target);
            float forward = 0;
            if (dist > radius.getValueFloat() + 0.5f) {
                forward = 1;
            } else if (dist < radius.getValueFloat() - 0.5f) {
                forward = -1;
            }
            float strafe = direction;

            if (forward != 0) {
                if (strafe > 0) {
                    targetYaw += (forward > 0 ? -45 : 45);
                } else if (strafe < 0) {
                    targetYaw += (forward > 0 ? 45 : -45);
                }
            } else {
                targetYaw += (strafe > 0 ? -90 : 90);
            }

            double yawRad = Math.toRadians(targetYaw + 90);
            mc.player.setVelocity(Math.cos(yawRad) * speed, mc.player.getVelocity().y, Math.sin(yawRad) * speed);
        }
    }

    private void resetPerspective() {
        if (thirdPersonMode.getValue() && mc.options != null && mc.options.getPerspective() != oldPerspective) {
            mc.options.setPerspective(oldPerspective);
        }
    }

    private float getYawToEntity(Entity entity) {
        double diffX = entity.getX() - mc.player.getX();
        double diffZ = entity.getZ() - mc.player.getZ();
        return (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0);
    }
}
