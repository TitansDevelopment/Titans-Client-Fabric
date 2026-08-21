package dev.lvstrng.argon.module.modules.movement;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.ModuleManager;
import dev.lvstrng.argon.module.modules.latency.Blink;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Timer extends Module {

    private final NumberSetting time = new NumberSetting(EncryptedString.of("Time"), 0.1f, 10.0f, 1.0f, 0.1f);

    private final BooleanSetting timerAfterVelocity = new BooleanSetting(EncryptedString.of("TimerAfterVelocity"), false);
    private final NumberSetting timerAfterVelocityVal = new NumberSetting(EncryptedString.of("TimerAfterVelocityVal"), 0.1f, 10.0f, 1.0f, 0.1f);

    private final BooleanSetting timerAfterFallDamage = new BooleanSetting(EncryptedString.of("TimerAfterFallDamage"), false);
    private final NumberSetting timerAfterFallDamageVal = new NumberSetting(EncryptedString.of("TimerAfterFallDamageVal"), 0.1f, 10.0f, 1.0f, 0.1f);

    private final BooleanSetting timerAtBlink = new BooleanSetting(EncryptedString.of("TimerAtBlink"), false);
    private final NumberSetting timerAtBlinkVal = new NumberSetting(EncryptedString.of("TimerAtBlinkVal"), 0.1f, 10.0f, 1.0f, 0.1f);

    public static float currentMultiplier = 1.0f;

    public Timer() {
        super(EncryptedString.of("Timer"),
                EncryptedString.of("Modifies the game tick speed"),
                -1,
                Category.MOVEMENT);
        addSettings(time, timerAfterVelocity, timerAfterVelocityVal, timerAfterFallDamage, timerAfterFallDamageVal, timerAtBlink, timerAtBlinkVal);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        currentMultiplier = 1.0f;
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        float targetMultiplier = time.getValueFloat();

        if (timerAfterVelocity.getValue() && mc.player.hurtTime > 0) {
            // Very basic heuristic for velocity vs fall damage. 
            // In a real client you'd intercept the packets.
            if (mc.player.fallDistance > 3.0f && timerAfterFallDamage.getValue()) {
                targetMultiplier = timerAfterFallDamageVal.getValueFloat();
            } else {
                targetMultiplier = timerAfterVelocityVal.getValueFloat();
            }
        } else if (timerAfterFallDamage.getValue() && mc.player.hurtTime > 0 && mc.player.fallDistance > 3.0f) {
            targetMultiplier = timerAfterFallDamageVal.getValueFloat();
        }

        if (timerAtBlink.getValue()) {
            Blink blink = ModuleManager.getInstance().getModule(Blink.class);
            if (blink != null && blink.isEnabled()) {
                targetMultiplier = timerAtBlinkVal.getValueFloat();
            }
        }

        currentMultiplier = targetMultiplier;
    }
}
