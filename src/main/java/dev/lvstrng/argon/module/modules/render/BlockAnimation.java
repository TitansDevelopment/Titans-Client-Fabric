package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class BlockAnimation extends Module {

    public final ModeSetting<AnimationMode> animationMode = new ModeSetting<>(EncryptedString.of("BlockAnimations"), AnimationMode.Minimalistic, AnimationMode.class);
    public final NumberSetting height = new NumberSetting(EncryptedString.of("Height"), -0.5, 1.5, 0.1, 0.1);
    public final BooleanSetting fakeBlock = new BooleanSetting(EncryptedString.of("FakeBlock"), false);
    public final BooleanSetting onlyWhileKillAura = new BooleanSetting(EncryptedString.of("OnlyWhileKillAura"), false);
    public final NumberSetting speed = new NumberSetting(EncryptedString.of("Speed"), 0.1, 3.0, 1.0, 0.1);

    public enum AnimationMode {
        None, _1_7, Wiggle, Minimalistic, Swong, Jello, Exhibition, Exhibition2, Forward, Jigsaw, Violence, Sigma, Spin
    }

    public BlockAnimation() {
        super(EncryptedString.of("BlockAnimation"),
                EncryptedString.of("Customizes block animations"),
                -1,
                Category.RENDER);
        addSettings(animationMode, height, fakeBlock, onlyWhileKillAura, speed);
    }
}
