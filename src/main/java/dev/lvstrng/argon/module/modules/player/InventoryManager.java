package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class InventoryManager extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.OpenInv, Mode.class);
    private final MinMaxSetting startDelay = new MinMaxSetting(EncryptedString.of("StartDelay"), 0, 1000, 150, 200, 1);
    private final BooleanSetting autoCloseInv = new BooleanSetting(EncryptedString.of("AutoCloseInv"), false);

    // Actions
    private final BooleanSetting sort = new BooleanSetting(EncryptedString.of("Sort"), true);
    private final BooleanSetting armor = new BooleanSetting(EncryptedString.of("Armor"), true);
    private final BooleanSetting clean = new BooleanSetting(EncryptedString.of("Clean"), true);
    private final BooleanSetting merge = new BooleanSetting(EncryptedString.of("Merge"), true);

    private long invOpenTime = -1;
    private long lastActionTime = -1;

    public enum Mode {
        OpenInv, SpoofInvOther, SpoofInv, Basic
    }

    public InventoryManager() {
        super(EncryptedString.of("InventoryManager"),
                EncryptedString.of("Automatically manages your inventory"),
                -1,
                Category.PLAYER);
        addSettings(mode, startDelay, autoCloseInv, sort, armor, clean, merge);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mode.getValue() == Mode.OpenInv && mc.currentScreen instanceof InventoryScreen) {
            if (invOpenTime == -1) {
                invOpenTime = System.currentTimeMillis();
            }
            
            long currentStartDelay = (long) (startDelay.getMin() + Math.random() * (startDelay.getMax() - startDelay.getMin()));
            if (System.currentTimeMillis() - invOpenTime < currentStartDelay) return;
            
            // Basic delay mechanism for actions
            if (System.currentTimeMillis() - lastActionTime > 150) {
                // TODO: Implement complex sorting, armor equip, clean, and merge algorithms.
                // It iterates over inventory slots and uses mc.interactionManager.clickSlot
                lastActionTime = System.currentTimeMillis();
            }
        } else {
            invOpenTime = -1;
            lastActionTime = -1;
        }
    }
}
