package dev.lvstrng.argon.test;

import dev.lvstrng.argon.event.EventBus;
import dev.lvstrng.argon.event.Subscribe;
import dev.lvstrng.argon.event.events.TickEvent;
import dev.lvstrng.argon.event.events.TickEvent.Phase;

public class TestMain {
    public static void main(String[] args) {
        System.out.println("Registering...");
        EventBus.register(new TestMain());
        System.out.println("Posting event...");
        EventBus.post(new TickEvent(Phase.START));
        System.out.println("Done.");
    }

    @Subscribe
    public void onTick(TickEvent event) {
        System.out.println("Tick event received! Phase: " + event.getPhase());
    }
}
