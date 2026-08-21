package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public final class FastUse extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Packet, Mode.class);
    private final BooleanSetting onlyWhileMoving = new BooleanSetting(EncryptedString.of("OnlyWhileMoving"), false);
    private final NumberSetting packets = new NumberSetting(EncryptedString.of("Packets"), 2, 31, 20, 1);
    private final BooleanSetting onlyAtFullLife = new BooleanSetting(EncryptedString.of("OnlyAtFullLife"), false);
    private final BooleanSetting onlyOnGround = new BooleanSetting(EncryptedString.of("OnlyOnGround"), false);
    
    // Items
    private final BooleanSetting food = new BooleanSetting(EncryptedString.of("Food"), true);
    private final BooleanSetting bow = new BooleanSetting(EncryptedString.of("Bow"), true);
    private final BooleanSetting other = new BooleanSetting(EncryptedString.of("Other"), true);

    public enum Mode {
        Packet, TimeManipulation, NewPacket, Grim_1_17
    }

    public FastUse() {
        super(EncryptedString.of("FastUse"),
                EncryptedString.of("Speeds up item usage by sending extra packets"),
                -1,
                Category.PLAYER);
        addSettings(mode, onlyWhileMoving, packets, onlyAtFullLife, onlyOnGround, food, bow, other);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (onlyWhileMoving.getValue() && mc.player.forwardSpeed == 0 && mc.player.sidewaysSpeed == 0) return;
        if (onlyAtFullLife.getValue() && mc.player.getHealth() < mc.player.getMaxHealth()) return;
        if (onlyOnGround.getValue() && !mc.player.isOnGround()) return;

        if (mc.player.isUsingItem()) {
            ItemStack stack = mc.player.getActiveItem();
            boolean isValidItem = false;
            
            if (food.getValue() && stack.contains(DataComponentTypes.FOOD)) isValidItem = true;
            if (bow.getValue() && stack.getItem() instanceof BowItem) isValidItem = true;
            if (other.getValue() && stack.getItem() instanceof PotionItem) isValidItem = true;

            if (isValidItem && mc.player.getItemUseTime() > 2) {
                switch (mode.getValue()) {
                    case Packet -> {
                        for (int i = 0; i < packets.getValueInt(); i++) {
                            if (mc.getNetworkHandler() != null) {
                                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(mc.player.isOnGround(), false));
                            }
                        }
                        mc.player.stopUsingItem(); // Finish use locally
                    }
                    case NewPacket, Grim_1_17 -> {
                        for (int i = 0; i < packets.getValueInt(); i++) {
                            if (mc.getNetworkHandler() != null) {
                                mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(), false));
                            }
                        }
                        mc.player.stopUsingItem();
                    }
                    case TimeManipulation -> {
                        // Managed in Timer or similar hook. 
                        // Simplified packet burst as fallback.
                    }
                }
            }
        }
    }
}
