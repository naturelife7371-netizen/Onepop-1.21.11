package rina.onepop.club.client.event.entity;

import rina.onepop.club.api.event.Event;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

/**
 * @author SrRina
 * @since 08/02/2021 at 15:31
 **/
public class PlayerDamageBlockEvent extends Event {
    private BlockPos pos;
    private Direction facing;

    public PlayerDamageBlockEvent(BlockPos pos, Direction facing) {
        this.pos = pos;
        this.facing = facing;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Direction getFacing() {
        return facing;
    }
}
