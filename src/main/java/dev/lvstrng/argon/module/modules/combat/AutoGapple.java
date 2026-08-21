package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import org.lwjgl.glfw.GLFW;
import dev.lvstrng.argon.utils.MouseSimulation;

public final class AutoGapple extends Module {

    private final MinMaxSetting health = new MinMaxSetting(EncryptedString.of("Health"), 0, 20, 1, 13, 15);
    private final BooleanSetting considerTargetHealth = new BooleanSetting(EncryptedString.of("ConsiderTargetHealth"), false);
    private final BooleanSetting notWhileKillAura = new BooleanSetting(EncryptedString.of("NotWhileKillAura"), false);
    private final BooleanSetting whileRegeneration = new BooleanSetting(EncryptedString.of("WhileRegeneration"), false);
    private final BooleanSetting jumpAndPressS = new BooleanSetting(EncryptedString.of("JumpAndPressS"), false);
    private final BooleanSetting silentSlotSwitching = new BooleanSetting(EncryptedString.of("SilentSlotSwitching"), true);

    private boolean isEating = false;
    private int oldSlot = -1;

    public AutoGapple() {
        super(EncryptedString.of("AutoGapple"),
                EncryptedString.of("Automatically eats golden apples when low on health"),
                -1,
                Category.COMBAT);
        addSettings(health, considerTargetHealth, notWhileKillAura, whileRegeneration, jumpAndPressS, silentSlotSwitching);
    }

    @Override
    public void onDisable() {
        stopEating();
        super.onDisable();
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (notWhileKillAura.getValue()) {
            KillAura aura = TitansClient.INSTANCE.getModuleManager().getModule(KillAura.class);
            if (aura != null && aura.isEnabled() && mc.player.getAttacking() != null) {
                stopEating();
                return;
            }
        }

        float currentHealth = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        float threshold = health.getRandomValueFloat();

        if (considerTargetHealth.getValue() && mc.player.getAttacking() instanceof PlayerEntity target) {
            float targetHealth = target.getHealth() + target.getAbsorptionAmount();
            if (currentHealth > targetHealth) {
                stopEating();
                return;
            }
        }

        boolean hasRegen = mc.player.hasStatusEffect(StatusEffects.REGENERATION);
        boolean hasAbsorption = mc.player.hasStatusEffect(StatusEffects.ABSORPTION);

        if (!whileRegeneration.getValue() && hasRegen && hasAbsorption) {
            stopEating();
            return;
        }

        if (currentHealth <= threshold) {
            int gappleSlot = findGappleSlot();
            if (gappleSlot != -1) {
                startEating(gappleSlot);
            }
        } else {
            stopEating();
        }

        // Keep eating if active
        if (isEating && mc.player.isUsingItem()) {
            if (jumpAndPressS.getValue() && mc.player.isOnGround()) {
                mc.player.jump();
                // We could manipulate input, but setting velocity backward is simpler:
                mc.player.addVelocity(-Math.sin(Math.toRadians(mc.player.getYaw())) * 0.1, 0, Math.cos(Math.toRadians(mc.player.getYaw())) * 0.1);
            }
        } else if (isEating && !mc.player.isUsingItem()) {
            // Finished eating
            stopEating();
        }
    }

    private int findGappleSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.GOLDEN_APPLE || mc.player.getInventory().getStack(i).getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                return i;
            }
        }
        return -1;
    }

    private void startEating(int slot) {
        if (!isEating) {
            oldSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
            if (silentSlotSwitching.getValue()) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            } else {
                ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(slot);
            }
            MouseSimulation.mouseClick(GLFW.GLFW_MOUSE_BUTTON_RIGHT, 100); // Press use item
            isEating = true;
        }
    }

    private void stopEating() {
        if (isEating) {
            MouseSimulation.mouseRelease(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
            if (oldSlot != -1) {
                if (silentSlotSwitching.getValue()) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                } else {
                    ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(oldSlot);
                }
                oldSlot = -1;
            }
            isEating = false;
        }
    }
}
