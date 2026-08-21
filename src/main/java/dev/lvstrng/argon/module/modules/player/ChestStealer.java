package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.slot.SlotActionType;

public final class ChestStealer extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Default, Mode.class);
    private final MinMaxSetting startDelay = new MinMaxSetting(EncryptedString.of("StartDelay"), 0, 1000, 125, 175, 1);
    private final BooleanSetting instant = new BooleanSetting(EncryptedString.of("Instant"), false);
    private final MinMaxSetting cps = new MinMaxSetting(EncryptedString.of("CPS"), 0, 40, 17, 20, 1);
    private final BooleanSetting intelligent = new BooleanSetting(EncryptedString.of("Intelligent"), false);
    private final BooleanSetting autoClose = new BooleanSetting(EncryptedString.of("AutoClose"), true);

    private long chestOpenTime = -1;
    private long lastClickTime = -1;
    
    public enum Mode {
        Default, Experimental
    }

    public ChestStealer() {
        super(EncryptedString.of("ChestStealer"),
                EncryptedString.of("Automatically takes items from chests"),
                -1,
                Category.PLAYER);
        addSettings(mode, startDelay, instant, cps, intelligent, autoClose);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mc.currentScreen instanceof GenericContainerScreen screen) {
            if (chestOpenTime == -1) {
                chestOpenTime = System.currentTimeMillis();
            }

            long currentStartDelay = (long) (startDelay.getMin() + Math.random() * (startDelay.getMax() - startDelay.getMin()));
            if (System.currentTimeMillis() - chestOpenTime < currentStartDelay) {
                return;
            }

            Inventory inventory = screen.getScreenHandler().getInventory();
            boolean hasItems = false;
            
            for (int i = 0; i < inventory.size(); i++) {
                if (!inventory.getStack(i).isEmpty()) {
                    // Intelligent filtering check would go here
                    hasItems = true;

                    if (instant.getValue()) {
                        mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                    } else {
                        double currentCps = cps.getMin() + Math.random() * (cps.getMax() - cps.getMin());
                        long clickDelay = (long) (1000.0 / currentCps);

                        if (System.currentTimeMillis() - lastClickTime >= clickDelay) {
                            mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                            lastClickTime = System.currentTimeMillis();
                            return; // One click per tick max for humanization
                        }
                    }
                }
            }

            if (!hasItems && autoClose.getValue()) {
                mc.player.closeHandledScreen();
            }
        } else {
            chestOpenTime = -1;
            lastClickTime = -1;
        }
    }
}
