package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Notifications extends Module {

    private final BooleanSetting blur = new BooleanSetting(EncryptedString.of("Blur"), true);
    private final BooleanSetting avoidDuplications = new BooleanSetting(EncryptedString.of("AvoidDuplications"), true);
    private final ModeSetting<Position> position = new ModeSetting<>(EncryptedString.of("Position"), Position.Bottom_right, Position.class);
    
    private final NumberSetting duplicateTime = new NumberSetting(EncryptedString.of("DuplicateTime"), 0.0, 1.0, 0.2, 0.1);
    private final NumberSetting showDuration = new NumberSetting(EncryptedString.of("ShowDuration"), 0.0, 10.0, 2.5, 0.1);
    private final NumberSetting speed = new NumberSetting(EncryptedString.of("Speed"), 1, 10, 5, 1);
    
    private final ModeSetting<ColorMode> groupColorMode = new ModeSetting<>(EncryptedString.of("GroupColorMode"), ColorMode.Blank, ColorMode.class);
    private final ModeSetting<ColorMode> progressColorMode = new ModeSetting<>(EncryptedString.of("ProgressColorMode"), ColorMode.Notification_type, ColorMode.class);

    private final BooleanSetting moduleToggles = new BooleanSetting(EncryptedString.of("ModuleToggles"), false);
    private final BooleanSetting levelSystem = new BooleanSetting(EncryptedString.of("LevelSystem"), true);
    private final BooleanSetting configSystem = new BooleanSetting(EncryptedString.of("ConfigSystem"), true);

    public enum Position {
        Top_right, Top_left, Bottom_right, Bottom_left
    }

    public enum ColorMode {
        Client_color, Notification_type, Fade, Blank
    }

    public Notifications() {
        super(EncryptedString.of("Notifications"),
                EncryptedString.of("Displays on-screen notification popups"),
                -1,
                Category.RENDER);
        addSettings(blur, avoidDuplications, position, duplicateTime, showDuration, speed, groupColorMode, progressColorMode, moduleToggles, levelSystem, configSystem);
        setEnabled(true);
    }
}
