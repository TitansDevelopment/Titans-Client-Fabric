package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class TntESP extends Module {

    private final BooleanSetting deathCircle = new BooleanSetting(EncryptedString.of("DeathCircle"), true);
    private final NumberSetting smoothness = new NumberSetting(EncryptedString.of("Smoothness"), 8, 60, 32, 1);
    private final BooleanSetting displayDamage = new BooleanSetting(EncryptedString.of("DisplayDamage"), true);
    private final NumberSetting xCoord = new NumberSetting(EncryptedString.of("X-Coord"), 0, 100, 50, 1);
    private final NumberSetting yCoord = new NumberSetting(EncryptedString.of("Y-Coord"), 0, 100, 45, 1);

    public TntESP() {
        super(EncryptedString.of("TntESP"),
                EncryptedString.of("Highlights primed TNT and shows explosion radius"),
                -1,
                Category.RENDER);
        addSettings(deathCircle, smoothness, displayDamage, xCoord, yCoord);
    }
}
