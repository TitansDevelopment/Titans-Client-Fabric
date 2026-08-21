package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import dev.lvstrng.argon.event.Listener;

public interface AttackListener extends Listener {
    void onAttack(AttackEvent event);

    class AttackEvent extends CancellableEvent<AttackListener> {
        @Override
        public void fire(java.util.ArrayList<AttackListener> listeners) {
            for (AttackListener listener : listeners) {
                listener.onAttack(this);
                if (isCancelled()) return;
            }
        }

        @Override
        public Class<AttackListener> getListenerType() {
            return AttackListener.class;
        }
    }
}
