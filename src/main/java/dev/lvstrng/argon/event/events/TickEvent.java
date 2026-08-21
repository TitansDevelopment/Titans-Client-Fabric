package dev.lvstrng.argon.event.events;

public class TickEvent {
    public enum Phase {
        START, END
    }

    private final Phase phase;

    public TickEvent(Phase phase) {
        this.phase = phase;
    }

    public Phase getPhase() {
        return phase;
    }
}
