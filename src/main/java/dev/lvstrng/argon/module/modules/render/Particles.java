package dev.lvstrng.argon.module.modules.render;

import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.particle.ParticleTypes;

public final class Particles extends Module {

    private final BooleanSetting onlyWhileMoving = new BooleanSetting(EncryptedString.of("OnlyWhileMoving"), true);
    
    private final BooleanSetting useFlame = new BooleanSetting(EncryptedString.of("Use Flame"), false);
    private final NumberSetting flameDelay = new NumberSetting(EncryptedString.of("FlameDelay"), 1, 1000, 250, 10);

    private final BooleanSetting useHeart = new BooleanSetting(EncryptedString.of("Use Heart"), false);
    private final NumberSetting heartDelay = new NumberSetting(EncryptedString.of("HeartDelay"), 1, 1000, 250, 10);

    private long lastFlame = -1;
    private long lastHeart = -1;

    public Particles() {
        super(EncryptedString.of("Particles"),
                EncryptedString.of("Spawns particles at your feet"),
                -1,
                Category.RENDER);
        addSettings(onlyWhileMoving, useFlame, flameDelay, useHeart, heartDelay);
    }

    @Subscribe
    public void onTick(TickEvent event) {
        if (event.getPhase() != TickEvent.Phase.START || mc.player == null || mc.world == null) return;

        if (onlyWhileMoving.getValue() && mc.player.forwardSpeed == 0 && mc.player.sidewaysSpeed == 0) {
            return;
        }

        // TODO: ClientWorld.addParticle with coords is private in 1.21.1
        // Particle spawning temporarily disabled until proper API is found
        /*
        if (useFlame.getValue()) {
            if (System.currentTimeMillis() - lastFlame > flameDelay.getValueInt()) {
                mc.world.addParticle(mc.player.getX(), mc.player.getY(), mc.player.getZ(), 0.0, 0.0, ParticleTypes.FLAME);
                lastFlame = System.currentTimeMillis();
            }
        }
        
        if (useHeart.getValue()) {
            if (System.currentTimeMillis() - lastHeart > heartDelay.getValueInt()) {
                mc.world.addParticle(mc.player.getX(), mc.player.getY() + 2.0, mc.player.getZ(), 0.0, 0.0, ParticleTypes.HEART);
                lastHeart = System.currentTimeMillis();
            }
        }
        */
    }
}
