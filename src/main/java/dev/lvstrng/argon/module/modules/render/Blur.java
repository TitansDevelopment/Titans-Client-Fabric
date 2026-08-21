package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Blur extends Module {

    private final ModeSetting<BlurMode> mode = new ModeSetting<>(EncryptedString.of("Modes"), BlurMode.Kawase, BlurMode.class);
    private final NumberSetting sigma = new NumberSetting(EncryptedString.of("Sigma"), 4, 30, 7, 1);
    private final BooleanSetting inScreens = new BooleanSetting(EncryptedString.of("InScreens"), true);
    private final BooleanSetting blurEntities = new BooleanSetting(EncryptedString.of("BlurEntities"), false);
    
    private final BooleanSetting itemsOnGround = new BooleanSetting(EncryptedString.of("ItemsOnGround"), false);
    private final BooleanSetting itemsInHand = new BooleanSetting(EncryptedString.of("ItemsInHand"), false);
    private final BooleanSetting itemsInHotbar = new BooleanSetting(EncryptedString.of("ItemsInHotbar"), false);

    public enum BlurMode {
        Kawase, Gaussian, Box
    }

    public Blur() {
        super(EncryptedString.of("Blur"),
                EncryptedString.of("Applies a blur post-processing effect"),
                -1,
                Category.RENDER);
        addSettings(mode, sigma, inScreens, blurEntities, itemsOnGround, itemsInHand, itemsInHotbar);
    }
}
