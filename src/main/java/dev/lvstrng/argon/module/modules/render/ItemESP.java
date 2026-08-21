package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class ItemESP extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Box, Mode.class);
    private final BooleanSetting customItemnames = new BooleanSetting(EncryptedString.of("Render custom itemnames"), false);
    private final BooleanSetting applyNametagsRendering = new BooleanSetting(EncryptedString.of("Apply nametags rendering"), false);
    private final BooleanSetting onlyShowWhitelisted = new BooleanSetting(EncryptedString.of("Only show whitelisted items"), false);

    public enum Mode {
        Box, Vanilla
    }

    public ItemESP() {
        super(EncryptedString.of("ItemESP"),
                EncryptedString.of("Highlights dropped items in the world"),
                -1,
                Category.RENDER);
        addSettings(mode, customItemnames, applyNametagsRendering, onlyShowWhitelisted);
    }
}
