package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;

public final class Crafter extends Module {

    private final NumberSetting startDelay = new NumberSetting(EncryptedString.of("StartDelay"), 0, 1000, 100, 10);
    private final MinMaxSetting delay = new MinMaxSetting(EncryptedString.of("Delay"), 0, 400, 70, 120, 1);
    private final BooleanSetting smartDelay = new BooleanSetting(EncryptedString.of("SmartDelay"), true);

    private long craftingOpenTime = -1;
    private long lastClickTime = -1;

    public Crafter() {
        super(EncryptedString.of("Crafter"),
                EncryptedString.of("Automatically crafts the best available gear"),
                -1,
                Category.PLAYER);
        addSettings(startDelay, delay, smartDelay);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mc.currentScreen instanceof CraftingScreen screen) {
            if (craftingOpenTime == -1) {
                craftingOpenTime = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - craftingOpenTime < startDelay.getValueInt()) {
                return;
            }

            double currentDelay = delay.getMin() + Math.random() * (delay.getMax() - delay.getMin());
            if (System.currentTimeMillis() - lastClickTime >= currentDelay) {
                // TODO: Implement complex recipe calculation and grid filling
                // For now, we simulate humanization and timing structure.
                
                lastClickTime = System.currentTimeMillis();
            }
        } else {
            craftingOpenTime = -1;
            lastClickTime = -1;
        }
    }
}
