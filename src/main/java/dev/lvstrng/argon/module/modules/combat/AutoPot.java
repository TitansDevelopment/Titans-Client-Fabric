package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import dev.lvstrng.argon.utils.MouseSimulation;
import dev.lvstrng.argon.utils.TimerUtils;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public final class AutoPot extends Module {

    private final MinMaxSetting pitchSpeed = new MinMaxSetting(EncryptedString.of("PitchSpeed"), 0, 180, 1, 30, 50);
    private final NumberSetting healHearts = new NumberSetting(EncryptedString.of("HealHearts"), 2, 20, 14, 1);
    private final BooleanSetting instant = new BooleanSetting(EncryptedString.of("Instant"), true);
    private final MinMaxSetting delayBeforeClick = new MinMaxSetting(EncryptedString.of("TickDelayBeforeClick"), 0, 7, 1, 0, 0);
    private final MinMaxSetting delayBetweenClick = new MinMaxSetting(EncryptedString.of("TickDelayBetweenClick"), 0, 7, 1, 0, 0);
    private final MinMaxSetting delayAfterClick = new MinMaxSetting(EncryptedString.of("TickDelayAfterClick"), 0, 7, 1, 1, 1);
    
    private final BooleanSetting silentSlotSwitching = new BooleanSetting(EncryptedString.of("SilentSlotSwitching"), true);
    private final BooleanSetting hotbarOnly = new BooleanSetting(EncryptedString.of("HotbarOnly"), true);
    private final BooleanSetting notWhileKillAura = new BooleanSetting(EncryptedString.of("NotWhileKillAura"), true);

    // Simplification for Potions options: Health, Speed, Regeneration
    private final BooleanSetting potHealth = new BooleanSetting(EncryptedString.of("Pot Health"), true);
    private final BooleanSetting potSpeed = new BooleanSetting(EncryptedString.of("Pot Speed"), true);
    private final BooleanSetting potRegen = new BooleanSetting(EncryptedString.of("Pot Regeneration"), true);

    private final TimerUtils timer = new TimerUtils();
    private int step = 0; // 0=idle, 1=switching, 2=throwing, 3=returning
    private int oldSlot = -1;
    private int potSlot = -1;

    public AutoPot() {
        super(EncryptedString.of("AutoPot"),
                EncryptedString.of("Automatically throws splash potions"),
                -1,
                Category.COMBAT);
        addSettings(pitchSpeed, healHearts, instant, delayBeforeClick, delayBetweenClick, delayAfterClick, silentSlotSwitching, hotbarOnly, notWhileKillAura, potHealth, potSpeed, potRegen);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (notWhileKillAura.getValue()) {
            KillAura aura = TitansClient.INSTANCE.getModuleManager().getModule(KillAura.class);
            if (aura != null && aura.isEnabled() && mc.player.getAttacking() != null) {
                return;
            }
        }

        if (step == 0) {
            potSlot = findBestPotion();
            if (potSlot != -1) {
                if (instant.getValue()) {
                    throwInstant(potSlot);
                } else {
                    step = 1;
                    oldSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
                }
            }
        } else if (step == 1) {
            // Legit mode - Switch and aim down
            if (mc.player.getPitch() < 90f) {
                mc.player.setPitch(Math.min(90f, mc.player.getPitch() + pitchSpeed.getRandomValueFloat()));
                return; // Wait until pitched down
            }
            
            if (silentSlotSwitching.getValue()) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(potSlot));
            } else {
                ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(potSlot);
            }
            
            step = 2;
            timer.reset();
        } else if (step == 2) {
            if (timer.delay(delayBeforeClick.getRandomValueInt() * 50L)) {
                MouseSimulation.mouseClick(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
                step = 3;
                timer.reset();
            }
        } else if (step == 3) {
            if (timer.delay(delayAfterClick.getRandomValueInt() * 50L)) {
                if (silentSlotSwitching.getValue()) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                } else {
                    ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(oldSlot);
                }
                step = 0;
            }
        }
    }

    private void throwInstant(int slot) {
        int previousSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
        
        // Silent Switch
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        
        // Silent Pitch down
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(mc.player.getYaw(), 90f, mc.player.isOnGround(), false));
        
        // Throw
        // We simulate a right click packet sequence
        mc.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
        
        // Restore Pitch
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), false));
        
        // Restore Slot
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
    }

    private int findBestPotion() {
        int maxSlot = hotbarOnly.getValue() ? 9 : 36;
        for (int i = 0; i < maxSlot; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.SPLASH_POTION) {
                PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
                if (contents != null) {
                    for (StatusEffectInstance effect : contents.getEffects()) {
                        if (potHealth.getValue() && effect.getEffectType() == StatusEffects.INSTANT_HEALTH) {
                            if (mc.player.getHealth() <= healHearts.getValueFloat()) return i;
                        }
                        if (potSpeed.getValue() && effect.getEffectType() == StatusEffects.SPEED) {
                            if (!mc.player.hasStatusEffect(StatusEffects.SPEED)) return i;
                        }
                        if (potRegen.getValue() && effect.getEffectType() == StatusEffects.REGENERATION) {
                            if (!mc.player.hasStatusEffect(StatusEffects.REGENERATION) && mc.player.getHealth() <= healHearts.getValueFloat()) return i;
                        }
                    }
                }
            }
        }
        return -1;
    }
}
