package dev.lvstrng.argon.event;

import dev.lvstrng.argon.event.events.PacketReceiveEvent;
import dev.lvstrng.argon.event.events.PacketSendEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Acts as a scalable bridge between the dependency-free Java Agent and the Core Client logic.
 * Uses a central registry to map event IDs to their respective creation logic, avoiding bloated if-else chains.
 */
public class EventFactory {
    
    // Scalable registry for all agent-based events
    private static final Map<String, Function<Object[], Object>> creators = new HashMap<>();

    static {
        // --- Network Events ---
        creators.put("PACKET_RECEIVE", args -> {
            if (args.length > 0 && args[0] instanceof net.minecraft.network.packet.Packet) {
                return new PacketReceiveEvent((net.minecraft.network.packet.Packet<?>) args[0]);
            }
            return null;
        });

        creators.put("PACKET_SEND", args -> {
            if (args.length > 0 && args[0] instanceof net.minecraft.network.packet.Packet) {
                return new PacketSendEvent((net.minecraft.network.packet.Packet<?>) args[0]);
            }
            return null;
        });
        
        // --- Rendering Events ---
        creators.put("GAME_RENDER_PRE", args -> createGameRenderEvent(args, dev.lvstrng.argon.event.events.GameRenderEvent.Phase.PRE));
        creators.put("GAME_RENDER_POST", args -> createGameRenderEvent(args, dev.lvstrng.argon.event.events.GameRenderEvent.Phase.POST));

        creators.put("HUD_RENDER_PRE", args -> createHudRenderEvent(args, dev.lvstrng.argon.event.events.HudRenderEvent.Phase.PRE));
        creators.put("HUD_RENDER_POST", args -> createHudRenderEvent(args, dev.lvstrng.argon.event.events.HudRenderEvent.Phase.POST));

        // --- Entity Events ---
        creators.put("ENTITY_RENDER_PRE", args -> createEntityRenderEvent(args, dev.lvstrng.argon.event.events.EntityRenderEvent.Phase.PRE));
        creators.put("ENTITY_RENDER_POST", args -> createEntityRenderEvent(args, dev.lvstrng.argon.event.events.EntityRenderEvent.Phase.POST));

        // --- Interaction Events ---
        creators.put("ATTACK", args -> new dev.lvstrng.argon.event.events.AttackEvent(null));
        creators.put("ITEM_USE", args -> new dev.lvstrng.argon.event.events.ItemUseEvent());
        creators.put("BLOCK_BREAKING", args -> {
            if (args.length >= 2 && args[0] instanceof net.minecraft.util.math.BlockPos && args[1] instanceof net.minecraft.util.math.Direction) {
                return new dev.lvstrng.argon.event.events.BlockBreakingEvent(
                        (net.minecraft.util.math.BlockPos) args[0],
                        (net.minecraft.util.math.Direction) args[1]
                );
            }
            return null;
        });
    }
    
    private static dev.lvstrng.argon.event.events.EntityRenderEvent createEntityRenderEvent(Object[] args, dev.lvstrng.argon.event.events.EntityRenderEvent.Phase phase) {
        if (args.length >= 9 && args[0] instanceof net.minecraft.entity.Entity) {
            try {
                net.minecraft.entity.Entity entity = (net.minecraft.entity.Entity) args[0];
                float tickDelta = (Float) args[5];
                net.minecraft.client.util.math.MatrixStack matrices = (net.minecraft.client.util.math.MatrixStack) args[6];
                net.minecraft.client.render.VertexConsumerProvider vertexConsumers = (net.minecraft.client.render.VertexConsumerProvider) args[7];
                int light = (Integer) args[8];
                
                return new dev.lvstrng.argon.event.events.EntityRenderEvent(entity, matrices, vertexConsumers, light, tickDelta, phase);
            } catch (Throwable t) { t.printStackTrace(); }
        }
        return null;
    }

    private static dev.lvstrng.argon.event.events.GameRenderEvent createGameRenderEvent(Object[] args, dev.lvstrng.argon.event.events.GameRenderEvent.Phase phase) {
        if (args.length > 0) {
            try {
                Object arg0 = args[0];
                float tickDelta = 0;
                if (arg0 instanceof net.minecraft.client.render.RenderTickCounter) {
                    tickDelta = ((net.minecraft.client.render.RenderTickCounter) arg0).getTickProgress(true);
                } else if (arg0 instanceof Float) {
                    tickDelta = (Float) arg0;
                }
                
                net.minecraft.client.util.math.MatrixStack matrixStack = new net.minecraft.client.util.math.MatrixStack();
                return new dev.lvstrng.argon.event.events.GameRenderEvent(matrixStack, tickDelta, phase);
            } catch (Throwable t) { t.printStackTrace(); }
        }
        return null;
    }

    private static dev.lvstrng.argon.event.events.HudRenderEvent createHudRenderEvent(Object[] args, dev.lvstrng.argon.event.events.HudRenderEvent.Phase phase) {
        if (args.length > 1) {
            try {
                net.minecraft.client.gui.DrawContext context = null;
                float tickDelta = 0;
                
                if (args[0] instanceof net.minecraft.client.gui.DrawContext) {
                    context = (net.minecraft.client.gui.DrawContext) args[0];
                }
                
                Object arg1 = args[1];
                if (arg1 instanceof net.minecraft.client.render.RenderTickCounter) {
                    tickDelta = ((net.minecraft.client.render.RenderTickCounter) arg1).getTickProgress(true);
                } else if (arg1 instanceof Float) {
                    tickDelta = (Float) arg1;
                }
                
                if (context != null) {
                    return new dev.lvstrng.argon.event.events.HudRenderEvent(context, tickDelta, phase);
                }
            } catch (Throwable t) { t.printStackTrace(); }
        }
        return null;
    }

    /**
     * Universal dispatcher called by Byte Buddy Interceptors in the Agent.
     * 
     * @param eventId The unique identifier of the event (e.g. "PACKET_RECEIVE").
     * @param args The raw arguments intercepted by Byte Buddy.
     * @return true if the event is Cancellable and was cancelled, false otherwise.
     */
    public static boolean dispatch(String eventId, Object... args) {
        Function<Object[], Object> creator = creators.get(eventId);
        if (creator != null) {
            try {
                Object event = creator.apply(args);
                if (event != null) {
                    EventBus.post(event);
                    if (event instanceof CancellableEvent) {
                        return ((CancellableEvent) event).isCancelled();
                    }
                }
            } catch (Exception e) {
                System.err.println("[EventFactory] Error creating or posting event: " + eventId);
                e.printStackTrace();
            }
        }
        return false; // Not cancelled or not handled
    }
}
