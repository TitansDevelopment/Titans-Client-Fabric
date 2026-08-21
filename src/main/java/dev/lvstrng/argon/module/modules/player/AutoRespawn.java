package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.DeathScreen;

public final class AutoRespawn extends Module {

    private final MinMaxSetting delay = new MinMaxSetting(EncryptedString.of("Delay"), 0.0, 5000.0, 1000.0, 2000.0, 1);
    private long deathTime = -1;

    public AutoRespawn() {
        super(EncryptedString.of("AutoRespawn"),
                EncryptedString.of("Automatically respawns you after dying"),
                -1,
                Category.PLAYER);
        addSettings(delay);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mc.currentScreen instanceof DeathScreen) {
            if (deathTime == -1) {
                deathTime = System.currentTimeMillis();
            } else {
                long waitTime = (long) (delay.getMin() + Math.random() * (delay.getMax() - delay.getMin()));
                if (System.currentTimeMillis() - deathTime >= waitTime) {
                    mc.player.requestRespawn();
                    mc.setScreen(null);
                    deathTime = -1;
                }
            }
        } else {
            deathTime = -1;
        }
    }
}
