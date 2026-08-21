package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class KeepSprint extends Module {

    private final BooleanSetting keepSprintOnGround = new BooleanSetting(EncryptedString.of("Keep Sprint (Ground)"), true);
    private final BooleanSetting keepSprintInAir = new BooleanSetting(EncryptedString.of("Keep Sprint (Air)"), true);

    private final NumberSetting slowdownOnGround = new NumberSetting(EncryptedString.of("Slowdown Ground"), 0.0f, 1.0f, 1.0f, 0.05f)
            .setDescription(EncryptedString.of("Velocity multiplier on the ground. 1.0 = No slowdown, 0.6 = Vanilla"));
    private final NumberSetting slowdownInAir = new NumberSetting(EncryptedString.of("Slowdown Air"), 0.0f, 1.0f, 1.0f, 0.05f)
            .setDescription(EncryptedString.of("Velocity multiplier in the air. 1.0 = No slowdown, 0.6 = Vanilla"));

    public KeepSprint() {
        super(EncryptedString.of("Keep Sprint"),
                EncryptedString.of("Prevents speed loss when attacking entities"),
                -1,
                Category.COMBAT);
        addSettings(keepSprintOnGround, keepSprintInAir, slowdownOnGround, slowdownInAir);
    }

    public Vec3d getModifiedVelocity(PlayerEntity player) {
        // Vanilla sets velocity to: getVelocity().multiply(0.6, 1.0, 0.6)
        double multiplier = player.isOnGround() ? slowdownOnGround.getValueFloat() : slowdownInAir.getValueFloat();
        
        // Since the Mixin redirects the setVelocity call, we take the original player velocity before it was modified
        // Wait, the Mixin parameter 'velocity' is already multiplied by 0.6!
        // We need to retrieve the player's true current velocity instead.
        Vec3d originalVelocity = player.getVelocity();
        return originalVelocity.multiply(multiplier, 1.0, multiplier);
    }

    public boolean shouldKeepSprinting(PlayerEntity player) {
        return player.isOnGround() ? keepSprintOnGround.getValue() : keepSprintInAir.getValue();
    }
}
