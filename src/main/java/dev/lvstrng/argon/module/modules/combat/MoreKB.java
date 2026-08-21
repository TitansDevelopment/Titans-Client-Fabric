package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.AttackEvent;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

public final class MoreKB extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.Packet, Mode.class);
    private final NumberSetting chance = new NumberSetting(EncryptedString.of("Chance"), 0.0f, 100.0f, 100.0f, 1.0f);
    private final BooleanSetting onlyAtSprinting = new BooleanSetting(EncryptedString.of("OnlyAtSprinting"), true);
    private final MinMaxSetting sprintResetTime = new MinMaxSetting(EncryptedString.of("SprintResetDelay (Ticks)"), 0, 10, 1, 0, 1);
    
    private final BooleanSetting doubleReset = new BooleanSetting(EncryptedString.of("DoubleSprintReset"), true);

    private int tickCounter = -1;
    private int phase = 0; // 0 = idle, 1 = wait delay, 2 = execute, 3 = double reset wait

    public enum Mode {
        STap, LegitSneak, Legit, Packet, DoublePacket
    }

    public MoreKB() {
        super(EncryptedString.of("MoreKB"),
                EncryptedString.of("Automatically performs sprint-resets to deal more knockback"),
                -1,
                Category.COMBAT);
        addSettings(mode, chance, onlyAtSprinting, sprintResetTime, doubleReset);
    }

    @Subscribe
    public void onAttack(AttackEvent event) {
        if (event.isCancelled() || mc.player == null) return;
        
        Entity target = event.getTarget();
        if (!(target instanceof LivingEntity)) return;

        if (onlyAtSprinting.getValue() && !mc.player.isSprinting()) return;
        
        if (Math.random() * 100.0 > chance.getValueFloat()) return;

        // Queue sprint reset
        tickCounter = sprintResetTime.getRandomValueInt();
        phase = 1;
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.getNetworkHandler() == null) return;

        if (phase == 1) {
            if (tickCounter <= 0) {
                executeReset();
                if (doubleReset.getValue()) {
                    phase = 3;
                    tickCounter = 2; // Short delay for double reset
                } else {
                    phase = 0;
                }
            } else {
                tickCounter--;
            }
        } else if (phase == 3) {
            if (tickCounter <= 0) {
                executeReset();
                phase = 0;
            } else {
                tickCounter--;
            }
        }
    }

    private void executeReset() {
        switch (mode.getValue()) {
            case Packet -> {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
            }
            case DoublePacket -> {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
            }
            case Legit -> {
                mc.player.setSprinting(false);
                if (mc.player.isOnGround()) {
                    mc.player.setSneaking(true);
                    mc.player.setSneaking(false);
                }
            }
            case LegitSneak -> {
                mc.player.setSneaking(true);
                mc.player.setSneaking(false);
            }
            case STap -> {
                // Since this runs for 1 tick, we simulate letting go of forward key (handled client side by just stopping sprint)
                mc.player.setSprinting(false);
            }
        }
    }
}
