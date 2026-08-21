package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class BreakIndicator extends Module {

    private final NumberSetting decimalPlaces = new NumberSetting(EncryptedString.of("DecimalPlaces"), 0, 4, 1, 1);
    private final NumberSetting scale = new NumberSetting(EncryptedString.of("Scale"), 1, 4, 2, 1);
    private final NumberSetting posX = new NumberSetting(EncryptedString.of("PosX"), 0, 100, 52, 1);
    private final NumberSetting posY = new NumberSetting(EncryptedString.of("PosY"), 0, 100, 50, 1);
    
    private final BooleanSetting background = new BooleanSetting(EncryptedString.of("BackGround"), true);

    private final ModeSetting<Animation> toggleAnimation = new ModeSetting<>(EncryptedString.of("ToggleAnimation"), Animation.easeInOutCubic, Animation.class);
    private final NumberSetting animationTime = new NumberSetting(EncryptedString.of("AnimationTime"), 0, 1000, 500, 10);

    public enum Animation {
        None, easeInOutCubic, easeOutQuint
    }

    public BreakIndicator() {
        super(EncryptedString.of("BreakIndicator"),
                EncryptedString.of("Displays block breaking progress on screen"),
                -1,
                Category.RENDER);
        addSettings(decimalPlaces, scale, posX, posY, background, toggleAnimation, animationTime);
    }
}
