package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import dev.lvstrng.argon.event.Listener;

public interface BlockBreakingListener extends Listener {
    void onBlockBreaking(BlockBreakingEvent event);

    class BlockBreakingEvent extends CancellableEvent<BlockBreakingListener> {
        @Override
        public void fire(java.util.ArrayList<BlockBreakingListener> listeners) {
            for (BlockBreakingListener listener : listeners) {
                listener.onBlockBreaking(this);
                if (isCancelled()) return;
            }
        }

        @Override
        public Class<BlockBreakingListener> getListenerType() {
            return BlockBreakingListener.class;
        }
    }
}
