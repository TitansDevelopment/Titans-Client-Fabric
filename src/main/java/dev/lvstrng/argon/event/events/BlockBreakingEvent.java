package dev.lvstrng.argon.event.events;

import dev.lvstrng.argon.event.CancellableEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BlockBreakingEvent extends CancellableEvent {
    public final BlockPos blockPos;
    public final Direction direction;

    public BlockBreakingEvent(BlockPos blockPos, Direction direction) {
        this.blockPos = blockPos;
        this.direction = direction;
    }
}
