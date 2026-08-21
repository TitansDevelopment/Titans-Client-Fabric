package dev.lvstrng.argon;

import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.events.ButtonEvent;
import dev.lvstrng.argon.module.ModuleManager;

public class EventBusTest {
    public static void test() {
        System.out.println("[TitansClient] Testing EventBus...");
        ModuleManager mm = TitansClient.INSTANCE.getModuleManager();
        System.out.println("[TitansClient] ModuleManager: " + mm);
        
        EventBus.post(new ButtonEvent(344, 0, 1));
        System.out.println("[TitansClient] EventBus test complete.");
    }
}
