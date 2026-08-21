package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class CustomCape extends Module {

    private final ModeSetting<CapeType> type = new ModeSetting<>(EncryptedString.of("Type"), CapeType.LabyMod, CapeType.class);
    private final BooleanSetting capePhysics = new BooleanSetting(EncryptedString.of("CapePhysics"), true);
    
    private final ModeSetting<PhysicsStyle> style = new ModeSetting<>(EncryptedString.of("Style"), PhysicsStyle.Smooth, PhysicsStyle.class);
    private final ModeSetting<MovementMode> movement = new ModeSetting<>(EncryptedString.of("Movement"), MovementMode.Simulation, MovementMode.class);
    private final ModeSetting<WindMode> wind = new ModeSetting<>(EncryptedString.of("Wind"), WindMode.None, WindMode.class);
    
    private final NumberSetting gravity = new NumberSetting(EncryptedString.of("Gravity"), 5, 32, 25, 1);
    private final NumberSetting heightMultiplier = new NumberSetting(EncryptedString.of("HeightMultiplier"), 4, 16, 6, 1);

    public enum CapeType {
        LabyMod, Mojang
    }

    public enum PhysicsStyle {
        Smooth, Blocky
    }

    public enum MovementMode {
        Simulation, Vanilla
    }

    public enum WindMode {
        None, Waves
    }

    public CustomCape() {
        super(EncryptedString.of("CustomCape"),
                EncryptedString.of("Equips a custom cape on your player model"),
                -1,
                Category.RENDER);
        addSettings(type, capePhysics, style, movement, wind, gravity, heightMultiplier);
    }
}
