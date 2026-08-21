package dev.lvstrng.argon.test;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.event.EventManager;
import dev.lvstrng.argon.event.events.HudListener;
import net.minecraft.client.gui.DrawContext;

public class TestEventManager implements HudListener {
    public static void main(String[] args) {
        System.out.println("Init EventManager...");
        EventManager em = new EventManager();
        
        TestEventManager listener = new TestEventManager();
        em.add(HudListener.class, listener);
        
        System.out.println("Firing event...");
        HudListener.HudEvent event = new HudListener.HudEvent(null, 1.0f);
        
        // Emulate EventManager.fireImpl(event)
        try {
            java.lang.reflect.Method m = EventManager.class.getDeclaredMethod("fireImpl", dev.lvstrng.argon.event.Event.class);
            m.setAccessible(true);
            m.invoke(em, event);
        } catch(Exception e) {
            e.printStackTrace();
        }
        System.out.println("Done.");
    }

    @Override
    public void onRenderHud(HudEvent event) {
        System.out.println("HudEvent received!");
    }
}
