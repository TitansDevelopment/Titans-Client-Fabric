package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class OldNotification extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Modes"), Mode.Windows, Mode.class);
    private final ModeSetting<Side> side = new ModeSetting<>(EncryptedString.of("Side"), Side.Right, Side.class);
    private final NumberSetting y = new NumberSetting(EncryptedString.of("Y"), 0.0, 100.0, 100.0, 1.0);
    private final NumberSetting animationTime = new NumberSetting(EncryptedString.of("AnimationTime"), 0.0, 1000.0, 400.0, 10.0);
    private final NumberSetting animationDuration = new NumberSetting(EncryptedString.of("AnimationDuration"), 0.0, 5000.0, 2000.0, 10.0);

    public enum Mode {
        Windows, Basic
    }

    public enum Side {
        Left, Right
    }

    public OldNotification() {
        super(EncryptedString.of("OldNotification"),
                EncryptedString.of("Displays alerts when a module is toggled"),
                -1,
                Category.RENDER);
        addSettings(mode, side, y, animationTime, animationDuration);
    }
}
