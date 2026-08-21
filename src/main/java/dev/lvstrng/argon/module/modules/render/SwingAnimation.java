package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.utils.EncryptedString;

public final class SwingAnimation extends Module {

    public SwingAnimation() {
        super(EncryptedString.of("SwingAnimation"),
                EncryptedString.of("Changes your first-person hand swing animation"),
                -1,
                Category.RENDER);
    }
}
