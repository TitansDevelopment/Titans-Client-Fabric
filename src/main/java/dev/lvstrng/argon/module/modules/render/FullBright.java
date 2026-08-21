package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public final class FullBright extends Module {

    private final ModeSetting<Mode> mode = new ModeSetting<>(EncryptedString.of("Mode"), Mode.NightVision, Mode.class);
    private final BooleanSetting other = new BooleanSetting(EncryptedString.of("Other"), true);
    
    private double oldGamma = -1;

    public enum Mode {
        NightVision, Gamma
    }

    public FullBright() {
        super(EncryptedString.of("FullBright"),
                EncryptedString.of("Makes the world fully bright"),
                -1,
                Category.RENDER);
        addSettings(mode, other);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.options != null) {
            oldGamma = mc.options.getGamma().getValue();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null && mode.getValue() == Mode.NightVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
        if (mc.options != null && oldGamma != -1) {
            mc.options.getGamma().setValue(oldGamma);
        }
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null) return;

        if (mode.getValue() == Mode.NightVision) {
            if (oldGamma != -1 && mc.options.getGamma().getValue() != oldGamma) {
                mc.options.getGamma().setValue(oldGamma);
            }
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        } else if (mode.getValue() == Mode.Gamma) {
            if (mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
            if (mc.options.getGamma().getValue() != 100.0) {
                mc.options.getGamma().setValue(100.0);
            }
        }
    }
}
