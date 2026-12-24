package rina.onepop.club.api.util.entity;

import rina.onepop.club.Onepop;
import rina.onepop.club.api.util.math.RotationUtil;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;

/**
 * @author SrRina
 * @since 14/02/2021 at 11:40
 **/
public class PlayerRotationUtil {
    public static void spamPacketRotation(Vec3 vec) {
        float[] rotate = RotationUtil.getPlaceRotation(vec);

        float yaw = rotate[0];
        float pitch = rotate[1];

        boolean flag = Onepop.MC.player != null && Onepop.MC.player.onGround();

        Onepop.MC.player.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, pitch, flag, false));
    }

    public static void spamPacketRotation(float yaw, float pitch) {
        boolean flag = Onepop.MC.player != null && Onepop.MC.player.onGround();

        Onepop.MC.player.connection.send(new ServerboundMovePlayerPacket.Rot(yaw, pitch, flag, false));
    }

    public static void manual(Vec3 vec) {
        float[] rotate = RotationUtil.getPlaceRotation(vec);

        float yaw = rotate[0];
        float pitch = rotate[1];

        PlayerUtil.setYaw(yaw);
        PlayerUtil.setPitch(pitch);
    }

    public static void manual(float yaw, float pitch) {
        PlayerUtil.setYaw(yaw);
        PlayerUtil.setPitch(pitch);
    }
}

