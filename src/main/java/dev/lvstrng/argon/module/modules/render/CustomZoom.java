package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class CustomZoom extends Module {

    private final NumberSetting zoomFactor = new NumberSetting(EncryptedString.of("ZoomFactor"), 1.0, 10.0, 4.0, 0.1);
    private final ModeSetting<Animation> animationModes = new ModeSetting<>(EncryptedString.of("AnimationModes"), Animation.easeOutQuint, Animation.class);
    private final NumberSetting animationTime = new NumberSetting(EncryptedString.of("AnimationTime"), 0.0, 1000.0, 200.0, 10.0);
    private final BooleanSetting fastZoom = new BooleanSetting(EncryptedString.of("FastZoom"), false);

    public enum Animation {
        None, easeOutQuint, easeInOutCubic
    }

    public CustomZoom() {
        super(EncryptedString.of("CustomZoom"),
                EncryptedString.of("Customizes the OptiFine zoom feature"),
                -1,
                Category.RENDER);
        addSettings(zoomFactor, animationModes, animationTime, fastZoom);
    }
}
