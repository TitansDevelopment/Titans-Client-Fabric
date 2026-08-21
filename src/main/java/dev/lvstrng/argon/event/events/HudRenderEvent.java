package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import net.minecraft.client.gui.DrawContext;

public class HudRenderEvent extends CancellableEvent {
    public enum Phase {
        PRE, POST
    }

    public final DrawContext context;
    public final float tickDelta;
    private final Phase phase;

    public HudRenderEvent(DrawContext context, float tickDelta, Phase phase) {
        this.context = context;
        this.tickDelta = tickDelta;
        this.phase = phase;
    }
    
    public Phase getPhase() {
        return phase;
    }
}
