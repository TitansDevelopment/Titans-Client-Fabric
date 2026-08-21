package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.AttackEvent;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class Reach extends Module {

    private final NumberSetting extraReachPlayers = new NumberSetting(EncryptedString.of("Extra Reach (Players)"), 0.0f, 3.0f, 0.2f, 0.1f)
            .setDescription(EncryptedString.of("Extra reach distance for players"));
            
    private final NumberSetting extraReachMobs = new NumberSetting(EncryptedString.of("Extra Reach (Mobs)"), 0.0f, 3.0f, 0.0f, 0.1f)
            .setDescription(EncryptedString.of("Extra reach distance for mobs/other entities"));

    private static final double VANILLA_REACH = 3.0; // Vanilla survival entity reach

    public Reach() {
        super(EncryptedString.of("Reach"),
                EncryptedString.of("Expands your attack hitbox reach"),
                -1,
                Category.COMBAT);
        addSettings(extraReachPlayers, extraReachMobs);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        // Reset reach to vanilla when disabled
        /*
        if (mc.player != null) {
            EntityAttributeInstance reachInstance = mc.player.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
            if (reachInstance != null) {
                reachInstance.setBaseValue(VANILLA_REACH);
            }
        }
        */
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        // Set the global client interaction range to the maximum of both settings
        // This allows the client to raycast far enough to find targets
        /*
        EntityAttributeInstance reachInstance = mc.player.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
        if (reachInstance != null) {
            double maxExtra = Math.max(extraReachPlayers.getValueFloat(), extraReachMobs.getValueFloat());
            reachInstance.setBaseValue(VANILLA_REACH + maxExtra);
        }
        */
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (mc.player == null || mc.crosshairTarget == null) return;

        if (mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();
            
            // Calculate actual distance to the hit target
            // Using distanceTo is a simple approximation; some anticheats measure eye-to-closest-hitbox-point
            double distance = mc.player.distanceTo(target);
            
            // Determine the maximum allowed distance for this specific entity type
            double maxAllowedDistance = VANILLA_REACH;
            if (target instanceof PlayerEntity) {
                maxAllowedDistance += extraReachPlayers.getValueFloat();
            } else {
                maxAllowedDistance += extraReachMobs.getValueFloat();
            }

            // If the entity is further than what is allowed by our specific settings, cancel the attack!
            // (The client raycasted it because we set the attribute to the max of both)
            if (distance > maxAllowedDistance) {
                event.cancel();
            }
        }
    }
}
