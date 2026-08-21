package dev.lvstrng.argon.module.modules.player;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.PacketSendListener;
import dev.lvstrng.argon.mixin.PlayerMoveC2SPacketAccessor;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public final class AntiHunger extends Module {

    public AntiHunger() {
        super(EncryptedString.of("AntiHunger"),
                EncryptedString.of("Reduces hunger loss by spoofing ground state"),
                -1,
                Category.PLAYER);
    }

    @Subscribe
    public void onPacketSend(PacketSendListener.PacketSendEvent event) {
        if (mc.player == null) return;
        
        if (event.getPacket() instanceof PlayerMoveC2SPacket packet) {
            // If we are not falling, we spoof onGround to false.
            if (mc.player.fallDistance <= 0.0f && !mc.interactionManager.isBreakingBlock()) {
                ((PlayerMoveC2SPacketAccessor) packet).setOnGround(false);
            }
        }
    }
}
