package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class StorageEsp extends Module {

    private final BooleanSetting modeBox = new BooleanSetting(EncryptedString.of("Box"), true);
    private final BooleanSetting modeBlockBox = new BooleanSetting(EncryptedString.of("BlockBox"), false);
    private final BooleanSetting mode3DCorner = new BooleanSetting(EncryptedString.of("3DCorner"), false);
    private final BooleanSetting modeReal2D = new BooleanSetting(EncryptedString.of("Real2D"), false);
    private final BooleanSetting modeCorner = new BooleanSetting(EncryptedString.of("Corner"), false);

    private final NumberSetting maxDistance = new NumberSetting(EncryptedString.of("MaxDistance"), 0, 32, 6, 1);
    
    // Shared parameters
    private final NumberSetting lineWidth = new NumberSetting(EncryptedString.of("LineWidth"), 0, 12, 2, 0.5);
    private final NumberSetting expand = new NumberSetting(EncryptedString.of("Expand"), -1, 1, 0, 0.1);

    public StorageEsp() {
        super(EncryptedString.of("StorageESP"),
                EncryptedString.of("Highlights storage blocks like chests"),
                -1,
                Category.RENDER);
        addSettings(modeBox, modeBlockBox, mode3DCorner, modeReal2D, modeCorner, maxDistance, lineWidth, expand);
    }
}
