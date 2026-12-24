package rina.onepop.club.api.tracker.impl;

import rina.onepop.club.Onepop;
import rina.onepop.club.api.tracker.Tracker;
import rina.onepop.club.api.util.network.PacketUtil;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;

/**
 * @author SrRina
 * @since 06/02/2021 at 00:59
 **/
public class RightMouseClickOnBlockTracker extends Tracker {
    private BlockPos pos;
    private Direction facing;
    private InteractionHand hand;

    private float facingX;
    private float facingY;
    private float facingZ;

    public RightMouseClickOnBlockTracker(BlockPos pos, Direction facing, InteractionHand hand, float facingX, float facingY, float facingZ) {
        super("Right Mouse Click On Block Tracker", new ServerboundUseItemOnPacket(hand == null ? InteractionHand.MAIN_HAND : hand,
                new BlockHitResult(new Vec3(facingX, facingY, facingZ), facing, pos, false), 0));

        this.pos = pos;
        this.facing = facing;
        this.hand = hand;

        this.facingX = facingX;
        this.facingY = facingY;
        this.facingZ = facingZ;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
    }

    public BlockPos getPos() {
        return pos;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacingX(float facingX) {
        this.facingX = facingX;
    }

    public float getFacingX() {
        return facingX;
    }

    public void setFacingY(float facingY) {
        this.facingY = facingY;
    }

    public float getFacingY() {
        return facingY;
    }

    public void setFacingZ(float facingZ) {
        this.facingZ = facingZ;
    }

    public float getFacingZ() {
        return facingZ;
    }

    public void setHand(InteractionHand hand) {
        this.hand = hand;
    }

    public InteractionHand getHand() {
        return hand;
    }

    @Override
    public void onPre() {
        if (this.hand != null) {
            Onepop.MC.player.swing(this.hand);
        }
    }

    @Override
    public void onPost() {
    }
}
