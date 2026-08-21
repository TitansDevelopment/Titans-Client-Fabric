package dev.lvstrng.argon.module.modules.combat;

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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import org.lwjgl.glfw.GLFW;

public final class AutoSoup extends Module {

    private final MinMaxSetting health = new MinMaxSetting(EncryptedString.of("Health"), 1, 20, 1, 11, 14);
    private final MinMaxSetting delayBeforeSwitch = new MinMaxSetting(EncryptedString.of("TickDelayBeforeSwitch"), 0, 7, 1, 1, 2);
    private final MinMaxSetting delayBeforeClick = new MinMaxSetting(EncryptedString.of("TickDelayBeforeClick"), 0, 7, 1, 1, 2);
    private final MinMaxSetting delayDrop = new MinMaxSetting(EncryptedString.of("TickDelayDrop"), 0, 7, 1, 1, 2);
    private final MinMaxSetting delayAfter = new MinMaxSetting(EncryptedString.of("TickDelayAfter"), 0, 7, 1, 1, 2);

    private final BooleanSetting drop = new BooleanSetting(EncryptedString.of("Drop"), true);
    private final NumberSetting dropBowlsIfMoreThan = new NumberSetting(EncryptedString.of("DropBowlsIfMoreThan"), 0, 64, 0, 1);
    private final BooleanSetting silent = new BooleanSetting(EncryptedString.of("Silent"), true);
    private final BooleanSetting stopClickingAtSouping = new BooleanSetting(EncryptedString.of("StopClickingAtSouping"), false);

    private final TimerUtils timer = new TimerUtils();
    private int step = 0; // 0=idle, 1=switching, 2=clicking, 3=dropping, 4=after
    private int oldSlot = -1;
    private int soupSlot = -1;
    
    public static boolean isSouping = false;

    public AutoSoup() {
        super(EncryptedString.of("AutoSoup"),
                EncryptedString.of("Automatically consumes mushroom stew"),
                -1,
                Category.COMBAT);
        addSettings(health, delayBeforeSwitch, delayBeforeClick, drop, dropBowlsIfMoreThan, delayDrop, delayAfter, silent, stopClickingAtSouping);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (step == 0) {
            isSouping = false;
            if (mc.player.getHealth() <= health.getRandomValueFloat()) {
                soupSlot = findSoupSlot();
                if (soupSlot != -1) {
                    if (timer.delay(delayBeforeSwitch.getRandomValueInt() * 50L)) {
                        step = 1;
                        isSouping = true;
                        timer.reset();
                    }
                }
            }
        } else if (step == 1) {
            oldSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
            if (silent.getValue()) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(soupSlot));
            } else {
                ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(soupSlot);
            }
            step = 2;
        } else if (step == 2) {
            if (timer.delay(delayBeforeClick.getRandomValueInt() * 50L)) {
                MouseSimulation.mouseClick(GLFW.GLFW_MOUSE_BUTTON_RIGHT, 100);
                step = drop.getValue() ? 3 : 4;
                timer.reset();
            }
        } else if (step == 3) {
            if (timer.delay(delayDrop.getRandomValueInt() * 50L)) {
                int bowlCount = countBowls();
                if (bowlCount > dropBowlsIfMoreThan.getValueInt()) {
                    mc.player.dropSelectedItem(false); // Drops the bowl
                }
                step = 4;
                timer.reset();
            }
        } else if (step == 4) {
            if (timer.delay(delayAfter.getRandomValueInt() * 50L)) {
                if (silent.getValue()) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                } else {
                    ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(oldSlot);
                }
                step = 0;
                isSouping = false;
                timer.reset();
            }
        }
    }

    private int findSoupSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.MUSHROOM_STEW) {
                return i;
            }
        }
        return -1;
    }

    private int countBowls() {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.BOWL) {
                count += mc.player.getInventory().getStack(i).getCount();
            }
        }
        return count;
    }
}
