package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class CustomItemPos extends Module {

    private final NumberSetting x = new NumberSetting(EncryptedString.of("X"), -1, 1, 0.13, 0.01);
    private final NumberSetting y = new NumberSetting(EncryptedString.of("Y"), -1, 1, 0.13, 0.01);
    private final NumberSetting z = new NumberSetting(EncryptedString.of("Z"), -1, 1, 0.04, 0.01);
    
    private final NumberSetting blockX = new NumberSetting(EncryptedString.of("BlockX"), -1, 1, -0.27, 0.01);
    private final NumberSetting blockY = new NumberSetting(EncryptedString.of("BlockY"), -1, 1, -0.04, 0.01);
    private final NumberSetting blockZ = new NumberSetting(EncryptedString.of("BlockZ"), -1, 1, 0, 0.01);

    private final NumberSetting scale = new NumberSetting(EncryptedString.of("Scale"), 0, 2, 0.2, 0.01);
    private final BooleanSetting leftHand = new BooleanSetting(EncryptedString.of("LeftHand"), false);

    public CustomItemPos() {
        super(EncryptedString.of("CustomItemPos"),
                EncryptedString.of("Customizes held item positions"),
                -1,
                Category.RENDER);
        addSettings(x, y, z, blockX, blockY, blockZ, scale, leftHand);
    }
}
