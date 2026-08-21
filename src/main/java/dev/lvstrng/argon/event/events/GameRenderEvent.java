package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import net.minecraft.client.util.math.MatrixStack;

public class GameRenderEvent extends CancellableEvent {
    public enum Phase {
        PRE, POST
    }

    public final MatrixStack matrices;
    public final float tickDelta;
    private final Phase phase;

    public GameRenderEvent(MatrixStack matrices, float tickDelta, Phase phase) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
        this.phase = phase;
    }
    
    public Phase getPhase() {
        return phase;
    }
}
