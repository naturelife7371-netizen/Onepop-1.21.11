package rina.onepop.club.api.util.entity;

import rina.onepop.club.api.util.network.PacketUtil;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.util.math.PositionUtil;
import me.rina.turok.util.TurokMath;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * @author SrRina
 * @since 16/02/2021 at 09:13
 **/
public class PlayerPositionUtil {
    public static void teleportation(BlockPos pos) {
        Vec3 vec = PositionUtil.toVec(pos);

        teleportation(vec);
    }

    public static void teleportation(Vec3 vec) {
        boolean flag = Onepop.MC.player != null && Onepop.MC.player.onGround();

        teleportation(vec, flag);
    }

    public static void teleportation(Vec3 vec, boolean onGround) {
        double x = vec.x;
        double y = vec.y;
        double z = vec.z;

        PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, onGround, false));
        PlayerUtil.setPosition(x, y, z);
    }

    public static void smooth(Vec3 vec, float partialTicks) {
        boolean flag = Onepop.MC.player != null && Onepop.MC.player.onGround();

        smooth(vec, flag, partialTicks);
    }

    public static void smooth(Vec3 vec, boolean onGround, float partialTicks) {
        Vec3 last = PlayerUtil.getVec();
        Vec3 interpolation = TurokMath.lerp(last, vec, partialTicks);

        PlayerUtil.setPosition(interpolation.x, interpolation.y, interpolation.z);
        PacketUtil.send(new ServerboundMovePlayerPacket.Pos(interpolation.x, interpolation.y, interpolation.z, onGround, false));
    }
}

