package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.StringSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class CustomName extends Module {

    private final ModeSetting<Modes> modes = new ModeSetting<>(EncryptedString.of("Modes"), Modes.AugustusName, Modes.class);
    private final ModeSetting<Format> formatting = new ModeSetting<>(EncryptedString.of("Name-Formatting"), Format.Xanax, Format.class);
    private final StringSetting customName = new StringSetting(EncryptedString.of("Custom name"), "Example Name");

    public enum Modes {
        AugustusName, IngameName, PCName, Custom
    }

    public enum Format {
        Xanax, Xanax2, Centaurus, Centaurus2, Skid, Simple
    }

    public CustomName() {
        super(EncryptedString.of("CustomName"),
                EncryptedString.of("Customizes your display name"),
                -1,
                Category.RENDER);
        addSettings(modes, formatting, customName);
    }
}
