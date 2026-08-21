package dev.lvstrng.argon.event;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A highly optimized, MethodHandle-based EventBus for dispatching client events.
 * It caches listeners per event type for O(1) lookup during the dispatch phase.
 */
public class EventBus {
    
    /**
     * Cache containing all registered listeners mapped directly to their specific event class.
     * CopyOnWriteArrayList ensures thread-safe, lock-free iteration during high-frequency event posting (e.g. TickEvent).
     */
    private static final Map<Class<?>, List<Listener>> listenerCache = new HashMap<>();

    /**
     * Registers all methods in the given object that are annotated with {@link Subscribe}.
     * 
     * @param subscriber The object containing the event handler methods.
     */
    public static synchronized void register(Object subscriber) {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        
        for (Method method : subscriber.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(Subscribe.class) && method.getParameterCount() == 1) {
                Class<?> eventClass = method.getParameterTypes()[0];
                method.setAccessible(true);
                
                try {
                    MethodHandle handle = lookup.unreflect(method);
                    listenerCache.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>())
                             .add(new Listener(subscriber, handle));
                } catch (IllegalAccessException e) {
                    System.err.println("[EventBus] Failed to register listener: " + method.getName());
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Unregisters all methods associated with the given object from the EventBus.
     * 
     * @param subscriber The object to unregister.
     */
    public static synchronized void unregister(Object subscriber) {
        listenerCache.values().forEach(list -> list.removeIf(l -> l.target == subscriber));
    }

    /**
     * Dispatches the given event to all registered listeners for that exact event type.
     * If a listener throws an exception, it is caught and logged, but subsequent listeners will still execute.
     * 
     * @param event The event instance to dispatch.
     */
    public static void post(Object event) {
        List<Listener> eventListeners = listenerCache.get(event.getClass());
        if (eventListeners != null) {
            for (Listener listener : eventListeners) {
                try {
                    listener.handle.invoke(listener.target, event);
                } catch (Throwable e) {
                    System.err.println("[EventBus] Exception thrown by listener for event: " + event.getClass().getSimpleName());
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Internal wrapper for a registered listener, holding the target instance and its fast MethodHandle.
     */
    private static class Listener {
        final Object target;
        final MethodHandle handle;

        Listener(Object target, MethodHandle handle) {
            this.target = target;
            this.handle = handle;
        }
    }
}
