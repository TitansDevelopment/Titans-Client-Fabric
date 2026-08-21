package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.ModuleManager;
import dev.lvstrng.argon.module.modules.combat.KillAura;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;

public final class AutoEat extends Module {

    private final MinMaxSetting hunger = new MinMaxSetting(EncryptedString.of("Hunger"), 0.0, 20.0, 20.0, 20.0, 1);
    private final BooleanSetting useGapple = new BooleanSetting(EncryptedString.of("UseGapple"), false);
    private final BooleanSetting silentSlotSwitching = new BooleanSetting(EncryptedString.of("SilentSlotSwitching"), true);
    private final BooleanSetting notWhileKillAura = new BooleanSetting(EncryptedString.of("NotWhileKillAura"), false);
    private final BooleanSetting notWhileScaffold = new BooleanSetting(EncryptedString.of("NotWhileScaffold"), true);

    private boolean isEating = false;
    private int oldSlot = -1;

    public AutoEat() {
        super(EncryptedString.of("AutoEat"),
                EncryptedString.of("Automatically eats food"),
                -1,
                Category.PLAYER);
        addSettings(hunger, useGapple, silentSlotSwitching, notWhileKillAura, notWhileScaffold);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (isEating && mc.player != null) {
            stopEating();
        }
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.interactionManager == null) return;

        KillAura killAura = ModuleManager.getInstance().getModule(KillAura.class);
        if (notWhileKillAura.getValue() && killAura != null && killAura.isEnabled() && killAura.getTarget() != null) {
            if (isEating) stopEating();
            return;
        }

        // Module scaffold = ModuleManager.getInstance().getModule(Scaffold.class);
        // if (notWhileScaffold.getValue() && scaffold != null && scaffold.isEnabled()) {
        //     if (isEating) stopEating();
        //     return;
        // }

        if (isEating) {
            if (!mc.player.isUsingItem()) {
                stopEating();
            }
            return;
        }

        if (mc.player.getHungerManager().getFoodLevel() < hunger.getMin()) { // Simplified random logic to min
            int foodSlot = findFoodSlot();
            if (foodSlot != -1) {
                startEating(foodSlot);
            }
        }
    }

    private int findFoodSlot() {
        int bestSlot = -1;
        float bestSaturation = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.contains(DataComponentTypes.FOOD)) {
                if (stack.isOf(Items.GOLDEN_APPLE) || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                    if (useGapple.getValue() && bestSlot == -1) {
                        bestSlot = i;
                    }
                } else {
                    float sat = stack.get(DataComponentTypes.FOOD).saturation();
                    if (sat > bestSaturation) {
                        bestSaturation = sat;
                        bestSlot = i;
                    }
                }
            }
        }
        return bestSlot;
    }

    private void startEating(int slot) {
        oldSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
        if (silentSlotSwitching.getValue()) {
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            }
        } else {
            ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(slot);
        }
        mc.options.useKey.setPressed(true);
        mc.interactionManager.interactItem(mc.player, mc.player.getActiveHand());
        isEating = true;
    }

    private void stopEating() {
        mc.options.useKey.setPressed(false);
        isEating = false;
        if (oldSlot != -1) {
            if (silentSlotSwitching.getValue()) {
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                }
            } else {
                ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(oldSlot);
            }
            oldSlot = -1;
        }
    }
}
