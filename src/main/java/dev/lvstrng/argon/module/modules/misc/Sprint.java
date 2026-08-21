package dev.lvstrng.argon.module.modules.misc;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Sprint extends Module {
    public Sprint() {
        super(EncryptedString.of("Sprint"), EncryptedString.of("Keeps you sprinting at all times"), -1, Category.MISC);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() == TickEvent.Phase.END && mc.player != null) {
            mc.player.setSprinting(mc.player.input.hasForwardMovement());
        }
    }
}
