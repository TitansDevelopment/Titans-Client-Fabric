package dev.lvstrng.argon.event.events;

public class ButtonEvent {
    public final int button;
    public final int action;
    public final long window;

    public ButtonEvent(int button, long window, int action) {
        this.button = button;
        this.window = window;
        this.action = action;
    }
}
