package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class AutoEnderPearl extends Module {

    private final BooleanSetting pearlOnKeyPressed = new BooleanSetting(EncryptedString.of("Pearl on key pressed"), false);
    private final BooleanSetting autoDisable = new BooleanSetting(EncryptedString.of("Auto disable"), true);
    private final BooleanSetting autoAirstuck = new BooleanSetting(EncryptedString.of("Auto airstuck"), true);
    private final BooleanSetting unstuckIfPearlDidntLand = new BooleanSetting(EncryptedString.of("Unstuck if combatPearl didn't land"), true);
    private final BooleanSetting onlyIfFallingIntoVoid = new BooleanSetting(EncryptedString.of("Only if player is falling into the void"), true);
    private final BooleanSetting avoidLandingNearOtherPlayers = new BooleanSetting(EncryptedString.of("Avoid landing near other players"), true);
    private final NumberSetting minFallDistanceIntoVoid = new NumberSetting(EncryptedString.of("Min fall distance into void"), 0.0, 10.0, 3.0, 1.0);
    private final BooleanSetting silentSlotSwitching = new BooleanSetting(EncryptedString.of("Silent slot switching"), true);

    private long throwTime = -1;
    private boolean stuck = false;

    public AutoEnderPearl() {
        super(EncryptedString.of("AutoEnderPearl"),
                EncryptedString.of("Throws a pearl when falling into the void"),
                -1,
                Category.PLAYER);
        addSettings(pearlOnKeyPressed, autoDisable, autoAirstuck, unstuckIfPearlDidntLand, onlyIfFallingIntoVoid, avoidLandingNearOtherPlayers, minFallDistanceIntoVoid, silentSlotSwitching);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        stuck = false;
        throwTime = -1;
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (stuck && autoAirstuck.getValue()) {
            mc.player.setVelocity(0, 0, 0); // basic airstuck
            if (unstuckIfPearlDidntLand.getValue() && System.currentTimeMillis() - throwTime > 12000) {
                stuck = false;
                if (autoDisable.getValue()) {
                    setEnabled(false);
                }
            }
            return;
        }

        if (pearlOnKeyPressed.getValue() && !mc.options.useKey.isPressed()) return;

        boolean isVoid = true;
        if (onlyIfFallingIntoVoid.getValue()) {
            if (mc.player.fallDistance < minFallDistanceIntoVoid.getValueFloat()) return;
            BlockPos playerPos = mc.player.getBlockPos();
            for (int y = playerPos.getY(); y > mc.world.getBottomY(); y--) {
                if (!mc.world.getBlockState(new BlockPos(playerPos.getX(), y, playerPos.getZ())).isAir()) {
                    isVoid = false;
                    break;
                }
            }
        }

        if (isVoid || !onlyIfFallingIntoVoid.getValue()) {
            int pearlSlot = getPearlSlot();
            if (pearlSlot != -1) {
                int oldSlot = ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).getSelectedSlot();
                
                if (silentSlotSwitching.getValue() && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(pearlSlot));
                } else {
                    ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(pearlSlot);
                }

                if (mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(mc.player.getYaw(), 90.0f, mc.player.isOnGround(), false));
                }

                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                throwTime = System.currentTimeMillis();

                if (silentSlotSwitching.getValue() && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(oldSlot));
                } else {
                    ((dev.lvstrng.argon.mixin.PlayerInventoryAccessor) mc.player.getInventory()).setSelectedSlot(oldSlot);
                }

                if (autoAirstuck.getValue()) {
                    stuck = true;
                } else if (autoDisable.getValue()) {
                    setEnabled(false);
                }
            }
        }
    }

    private int getPearlSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                return i;
            }
        }
        return -1;
    }
}
