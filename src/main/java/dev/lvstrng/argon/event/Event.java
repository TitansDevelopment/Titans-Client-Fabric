package dev.lvstrng.argon.event;

import java.util.ArrayList;

public abstract class Event<T extends Listener> {
	public void fire(ArrayList<T> listeners) {}

	public Class<T> getListenerType() { return null; }
}
