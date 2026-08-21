package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.AttackEvent;
import dev.lvstrng.argon.event.events.AttackListener;
import dev.lvstrng.argon.event.events.BlockBreakingListener;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;

public final class AutoTool extends Module {

    private final BooleanSetting tools = new BooleanSetting(EncryptedString.of("Tools"), true);
    private final BooleanSetting sword = new BooleanSetting(EncryptedString.of("Sword"), false);
    private final MinMaxSetting delayBeforeSwitch = new MinMaxSetting(EncryptedString.of("DelayBeforeSwitch"), 0.0, 5.0, 0.0, 0.0, 1);
    private final MinMaxSetting backSwitchDelay = new MinMaxSetting(EncryptedString.of("BackSwitchDelay"), 0.0, 20.0, 2.0, 3.0, 1);
    private final BooleanSetting onlyAtSneak = new BooleanSetting(EncryptedString.of("OnlyAtSneak"), false);
    private final BooleanSetting silent = new BooleanSetting(EncryptedString.of("Silent"), true);

    private int originalSlot = -1;
    private int ticksSinceInteraction = 0;

    public AutoTool() {
        super(EncryptedString.of("AutoTool"),
                EncryptedString.of("Automatically selects the best tool or weapon"),
                -1,
                Category.PLAYER);
        addSettings(tools, sword, delayBeforeSwitch, backSwitchDelay, onlyAtSneak, silent);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        revertSlot();
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        ticksSinceInteraction++;
        if (ticksSinceInteraction > backSwitchDelay.getMax() && originalSlot != -1) {
            revertSlot();
        }

        if (onlyAtSneak.getValue() && !mc.player.isSneaking()) {
            revertSlot();
            return;
        }

        if (tools.getValue() && mc.interactionManager != null && mc.interactionManager.isBreakingBlock() && mc.crosshairTarget instanceof BlockHitResult blockHit) {
            BlockState state = mc.world.getBlockState(blockHit.getBlockPos());
            int bestSlot = getBestToolSlot(state);
            if (bestSlot != -1 && bestSlot != ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot()) {
                switchSlot(bestSlot);
            }
            ticksSinceInteraction = 0;
        } else if (sword.getValue() && mc.crosshairTarget instanceof EntityHitResult entityHit && mc.options.attackKey.isPressed()) {
            int bestSlot = getBestSwordSlot();
            if (bestSlot != -1 && bestSlot != ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot()) {
                switchSlot(bestSlot);
            }
            ticksSinceInteraction = 0;
        }
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (sword.getValue()) {
            if (onlyAtSneak.getValue() && !mc.player.isSneaking()) return;
            int bestSlot = getBestSwordSlot();
            if (bestSlot != -1 && bestSlot != ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot()) {
                switchSlot(bestSlot);
            }
            ticksSinceInteraction = 0;
        }
    }

    private void switchSlot(int slot) {
        if (originalSlot == -1) {
            originalSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
        }
        if (silent.getValue()) {
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            }
        } else {
            ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(slot);
        }
    }

    private void revertSlot() {
        if (originalSlot != -1 && mc.player != null) {
            if (silent.getValue()) {
                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(originalSlot));
                }
            } else {
                ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(originalSlot);
            }
            originalSlot = -1;
        }
    }

    private int getBestToolSlot(BlockState state) {
        int bestSlot = -1;
        float bestSpeed = 1.0f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        return bestSlot;
    }

    private int getBestSwordSlot() {
        int bestSlot = -1;
        float bestDamage = 0.0f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem().getTranslationKey().toLowerCase().contains("sword")) {
                float damage = 7.0f;
                if (damage > bestDamage) {
                    bestDamage = damage;
                    bestSlot = i;
                }
            }
        }
        return bestSlot;
    }
}
