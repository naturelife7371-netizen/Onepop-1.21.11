package rina.onepop.club.api.util.math;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.util.network.PacketUtil;

/**
 * @author SrRina
 * @since 12/02/2021 at 12:20
 **/
public class PositionUtil {
    public static void setPosition(double x, double y, double z) {
        boolean onGround = Onepop.MC.player != null && Onepop.MC.player.onGround();
        PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, onGround, false));
        if (Onepop.MC.player != null) {
            Onepop.MC.player.setPos(x, y, z);
        }
    }

    public static BlockPos toBlockPos(double x, double y, double z) {
        return BlockPos.containing(x, y, z);
    }

    public static BlockPos toBlockPos(Vec3 pos) {
        return BlockPos.containing(pos.x, pos.y, pos.z);
    }

    public static Vec3 toVec(BlockPos pos) {
        return new Vec3(pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean collideBlockPos(BlockPos a, BlockPos b) {
        return a.getX() == b.getX() && a.getY() == b.getY() && a.getZ() == b.getZ();
    }

    public static Vec3 calculateHitPlace(BlockPos pos, Direction facing) {
        return new Vec3(pos.getX(), pos.getY(), pos.getZ()).add(0.5, 0.5, 0.5).add(new Vec3(facing.getStepX(), facing.getStepY(), facing.getStepZ()).scale(0.5));
    }
}