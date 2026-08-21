package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class CustomGlint extends Module {

    private final BooleanSetting remove = new BooleanSetting(EncryptedString.of("Remove"), false);
    private final BooleanSetting removeSwords = new BooleanSetting(EncryptedString.of("RemoveSwords"), false);
    private final BooleanSetting removeTools = new BooleanSetting(EncryptedString.of("RemoveTools"), false);
    private final BooleanSetting removeArmor = new BooleanSetting(EncryptedString.of("RemoveArmor"), false);
    private final BooleanSetting removeRest = new BooleanSetting(EncryptedString.of("RemoveRest"), false);
    
    private final BooleanSetting brighterEnchantments = new BooleanSetting(EncryptedString.of("BrighterEnchantments"), false);
    private final NumberSetting speed = new NumberSetting(EncryptedString.of("Speed"), 0.01, 10.0, 1.0, 0.1);

    public CustomGlint() {
        super(EncryptedString.of("CustomGlint"),
                EncryptedString.of("Customizes the enchantment glint effect"),
                -1,
                Category.RENDER);
        addSettings(remove, removeSwords, removeTools, removeArmor, removeRest, brighterEnchantments, speed);
    }
}
