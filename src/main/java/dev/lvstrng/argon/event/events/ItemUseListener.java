package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import dev.lvstrng.argon.event.Listener;

public interface ItemUseListener extends Listener {
    void onItemUse(ItemUseEvent event);

    class ItemUseEvent extends CancellableEvent<ItemUseListener> {
        @Override
        public void fire(java.util.ArrayList<ItemUseListener> listeners) {
            for (ItemUseListener listener : listeners) {
                listener.onItemUse(this);
                if (isCancelled()) return;
            }
        }

        @Override
        public Class<ItemUseListener> getListenerType() {
            return ItemUseListener.class;
        }
    }
}
