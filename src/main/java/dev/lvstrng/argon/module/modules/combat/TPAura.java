package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.TimerUtils;
import dev.lvstrng.argon.utils.WorldUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public final class TPAura extends Module {

    private final NumberSetting maxDistance = new NumberSetting(EncryptedString.of("Max Distance"), 5.0f, 100.0f, 50.0f, 1.0f);
    private final NumberSetting stepSize = new NumberSetting(EncryptedString.of("Step Size"), 1.0f, 10.0f, 8.0f, 0.5f)
            .setDescription(EncryptedString.of("Distance per teleport packet (Vanilla limit is usually 10)"));
    private final NumberSetting aps = new NumberSetting(EncryptedString.of("Attacks / Sec"), 1.0f, 20.0f, 5.0f, 1.0f);

    private final BooleanSetting targetPlayers = new BooleanSetting(EncryptedString.of("Target Players"), true);
    private final BooleanSetting targetMobs = new BooleanSetting(EncryptedString.of("Target Mobs"), false);
    private final BooleanSetting targetAnimals = new BooleanSetting(EncryptedString.of("Target Animals"), false);

    private final TimerUtils timer = new TimerUtils();

    public TPAura() {
        super(EncryptedString.of("TPAura"),
                EncryptedString.of("Attacks entities far away by teleporting to them"),
                -1,
                Category.COMBAT);
        addSettings(maxDistance, stepSize, aps, targetPlayers, targetMobs, targetAnimals);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        float delayMs = 1000.0f / aps.getValueFloat();

        if (timer.delay(delayMs)) {
            List<Entity> targets = findTargets();
            
            for (Entity target : targets) {
                attackTarget(target);
            }

            if (!targets.isEmpty()) {
                timer.reset();
            }
        }
    }

    private void attackTarget(Entity target) {
        Vec3d startPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        Vec3d targetPos = new Vec3d(target.getX(), target.getY(), target.getZ());

        List<Vec3d> path = computePath(startPos, targetPos);

        // 1. Teleport to target
        for (Vec3d pos : path) {
            sendPosition(pos);
        }

        // 2. Attack
        WorldUtils.hitEntity(target, true);

        // 3. Teleport back
        for (int i = path.size() - 1; i >= 0; i--) {
            sendPosition(path.get(i));
        }
        
        // 4. Confirm original position
        sendPosition(startPos);
    }

    private List<Vec3d> computePath(Vec3d start, Vec3d end) {
        List<Vec3d> path = new ArrayList<>();
        double distance = start.distanceTo(end);
        double step = stepSize.getValueFloat();
        
        // Ensure we don't snap to them if we're already close
        if (distance <= step) {
            path.add(end);
            return path;
        }

        int steps = (int) Math.ceil(distance / step);
        double dx = (end.x - start.x) / steps;
        double dy = (end.y - start.y) / steps;
        double dz = (end.z - start.z) / steps;

        for (int i = 1; i <= steps; i++) {
            path.add(new Vec3d(start.x + dx * i, start.y + dy * i, start.z + dz * i));
        }

        return path;
    }

    private void sendPosition(Vec3d pos) {
        if (mc.getNetworkHandler() != null) {
            // Using true for onGround as a simple spoof to prevent fall damage on some servers
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(pos.x, pos.y, pos.z, true, false));
        }
    }

    private List<Entity> findTargets() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(this::isValid)
                .sorted(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .limit(1) // Single target for now to avoid kicking for too many packets
                .collect(Collectors.toList());
    }

    private boolean isValid(Entity entity) {
        if (entity == mc.player || !entity.isAlive() || !(entity instanceof LivingEntity)) return false;
        if (mc.player.distanceTo(entity) > maxDistance.getValueFloat()) return false;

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

        return true;
    }
}
