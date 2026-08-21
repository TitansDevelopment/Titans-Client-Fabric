package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;

public class EntityRenderEvent extends CancellableEvent {
    public enum Phase {
        PRE, POST
    }

    public final Entity entity;
    public final MatrixStack matrices;
    public final VertexConsumerProvider vertexConsumers;
    public final int light;
    public final float tickDelta;
    private final Phase phase;

    public EntityRenderEvent(Entity entity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float tickDelta, Phase phase) {
        this.entity = entity;
        this.matrices = matrices;
        this.vertexConsumers = vertexConsumers;
        this.light = light;
        this.tickDelta = tickDelta;
        this.phase = phase;
    }

    public Phase getPhase() {
        return phase;
    }
}
