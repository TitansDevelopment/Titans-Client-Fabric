package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.AttackEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.MathUtils;
import dev.lvstrng.argon.utils.WorldUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.hit.EntityHitResult;

public final class Criticals extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Packet, Mode.class);
    private final NumberSetting chance = new NumberSetting(EncryptedString.of("Chance (%)"), 0, 100, 100, 1);
    private final BooleanSetting onlyWeapons = new BooleanSetting(EncryptedString.of("Only Weapons"), true);
    private final BooleanSetting onlyOnGround = new BooleanSetting(EncryptedString.of("Only On Ground"), true);
    private final BooleanSetting smart = new BooleanSetting(EncryptedString.of("Smart"), true)
            .setDescription(EncryptedString.of("Prevents critting if it wouldn't deal damage (e.g. shielded)"));

    public enum Mode {
        Packet, MiniJump
    }

    public Criticals() {
        super(EncryptedString.of("Criticals"),
                EncryptedString.of("Forces critical hits on attacks"),
                -1,
                Category.COMBAT);
        addSettings(mode, chance, onlyWeapons, onlyOnGround, smart);
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (mc.player == null || mc.world == null) return;

        // Ensure we are actually targeting an entity
        if (!(mc.crosshairTarget instanceof EntityHitResult hitResult)) return;
        Entity target = hitResult.getEntity();

        // 1. Settings Checks
        if (onlyWeapons.getValue() && !WorldUtils.isWeapon(mc.player.getMainHandStack())) return;
        if (onlyOnGround.getValue() && !mc.player.isOnGround()) return;
        
        // Don't crit if we are in liquid or climbing, as vanilla doesn't allow it anyway
        if (mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.isClimbing()) return;
        if (mc.player.hasStatusEffect(StatusEffects.BLINDNESS) || mc.player.hasVehicle()) return;

        // 2. Chance Check
        if (chance.getValueFloat() < 100 && MathUtils.randomInt(1, 100) > chance.getValueFloat()) {
            return;
        }

        // 3. Smart Check
        if (smart.getValue()) {
            // Check if the entity is a LivingEntity and if they are blocking or invulnerable
            if (target instanceof LivingEntity living) {
                if (living.isBlocking() || living.isInvulnerable()) {
                    return;
                }
                // If they recently took damage, they might be in invulnerability frames
                if (living.hurtTime > 0) {
                    return;
                }
            }
        }

        // 4. Execute Critical!
        if (mode.isMode(Mode.Packet)) {
            // The classic 4-packet strict bypass (simulates a very fast micro-jump)
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();

            // Hop up, then fall down slightly, then hop up less, then fall to ground
            // This guarantees the server sees a downward velocity phase (critical hit condition)
            sendPosition(x, y + 0.0625101, z, false);
            sendPosition(x, y, z, false);
            sendPosition(x, y + 0.0125, z, false);
            sendPosition(x, y, z, false);
            
            // Important: We do NOT need to set mc.player.fallDistance or onGround locally
            // because the AttackEvent will immediately be followed by mc.interactionManager.attackEntity,
            // which sends the interact packet. The server will process the position packets first!

        } else if (mode.isMode(Mode.MiniJump)) {
            // Legit-like mini jump. Will physically boost the player slightly.
            // Note: Since the attack happens in the same tick, the FIRST attack might not register as a crit
            // on strict servers because downward velocity hasn't started, but subsequent hits during the hop will.
            mc.player.addVelocity(0, 0.1, 0);
            // Some servers might accept it if we artificially set fall distance:
            mc.player.fallDistance = 0.1f;
            mc.player.setOnGround(false);
        }
    }

    private void sendPosition(double x, double y, double z, boolean onGround) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround, false));
        }
    }
}
