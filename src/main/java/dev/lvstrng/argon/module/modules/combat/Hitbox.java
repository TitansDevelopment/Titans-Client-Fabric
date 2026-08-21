package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class Hitbox extends Module {

    private final NumberSetting expandPlayers = new NumberSetting(EncryptedString.of("Expand Players"), 0.0f, 2.0f, 0.2f, 0.05f)
            .setDescription(EncryptedString.of("How much to expand player hitboxes"));
            
    private final NumberSetting expandMobs = new NumberSetting(EncryptedString.of("Expand Mobs"), 0.0f, 2.0f, 0.0f, 0.05f)
            .setDescription(EncryptedString.of("How much to expand mob hitboxes"));

    private final BooleanSetting ignoreInvisible = new BooleanSetting(EncryptedString.of("Ignore Invisible"), true);

    public Hitbox() {
        super(EncryptedString.of("Hitbox"),
                EncryptedString.of("Expands entity hitboxes, making them easier to hit"),
                -1,
                Category.COMBAT);
        addSettings(expandPlayers, expandMobs, ignoreInvisible);
    }

    public float getExtraMargin(Entity entity) {
        if (mc.player == null || entity == mc.player) return 0.0f;
        
        if (ignoreInvisible.getValue() && entity.isInvisible()) {
            return 0.0f;
        }

        if (entity instanceof PlayerEntity) {
            return expandPlayers.getValueFloat();
        } else {
            return expandMobs.getValueFloat();
        }
    }
}
