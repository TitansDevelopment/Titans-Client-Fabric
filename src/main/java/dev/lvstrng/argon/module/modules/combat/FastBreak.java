package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.BlockBreakingEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.Hand;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class FastBreak extends Module {
    private final BooleanSetting instant = new BooleanSetting(EncryptedString.of("Instant Break"), true)
            .setDescription(EncryptedString.of("Instantly sends the stop break packet"));
            
    private final NumberSetting delay = new NumberSetting(EncryptedString.of("Delay (ms)"), 0, 1000, 50, 10)
            .setDescription(EncryptedString.of("Delay before sending stop packet (if not instant)"));

    private final BooleanSetting cancelVanilla = new BooleanSetting(EncryptedString.of("Cancel Vanilla"), true)
            .setDescription(EncryptedString.of("Prevents the client from doing normal mining logic"));

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public FastBreak() {
        super(EncryptedString.of("Fast Break"),
                EncryptedString.of("Speeds up block breaking using packet manipulation"),
                -1,
                Category.COMBAT);
        addSettings(instant, delay, cancelVanilla);
    }

    @Subscribe
    public void onBlockBreak(BlockBreakingEvent event) {
        if (mc.player == null || mc.world == null) return;

        // Cancel the vanilla logic so we have full control over the break
        if (cancelVanilla.getValue()) {
            event.cancel();
            // Manually swing hand since we cancelled the vanilla attack
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        // Always send the START packet to notify the server we are breaking
        mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
                event.blockPos,
                event.direction
        ));

        if (instant.getValue()) {
            // Instant break: send STOP immediately
            mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                    event.blockPos,
                    event.direction
            ));
        } else {
            // Delayed break: queue the STOP packet
            scheduler.schedule(() -> {
                if (mc.player != null && mc.getNetworkHandler() != null) {
                    mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                            PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                            event.blockPos,
                            event.direction
                    ));
                }
            }, delay.getValueInt(), TimeUnit.MILLISECONDS);
        }
    }
}
