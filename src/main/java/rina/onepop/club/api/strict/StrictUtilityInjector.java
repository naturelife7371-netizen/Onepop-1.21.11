package rina.onepop.club.api.strict;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/**
 * @author Rina
 * @since 01/10/2021 at 10:07am
 **/
public class StrictUtilityInjector {
    public static void rotation(Packet<?> packet, float yaw, float pitch) {
        if (packet instanceof ServerboundMovePlayerPacket.PositionAndOnGround) {
            ServerboundMovePlayerPacket.PositionAndOnGround thePacket = (ServerboundMovePlayerPacket.PositionAndOnGround) packet;

            thePacket.yaw = yaw;
            thePacket.pitch = pitch;
        } else if (packet instanceof ServerboundMovePlayerPacket.LookAndOnGround) {
            ServerboundMovePlayerPacket.LookAndOnGround thePacket = (ServerboundMovePlayerPacket.LookAndOnGround) packet;

            thePacket.yaw = yaw;
            thePacket.pitch = pitch;
        } else if (packet instanceof ServerboundMovePlayerPacket.Full) {
            final ServerboundMovePlayerPacket.Full thePacket = (ServerboundMovePlayerPacket.Full) packet;

            thePacket.yaw = yaw;
            thePacket.pitch = pitch;
        } else if (packet instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket thePacket = (ServerboundMovePlayerPacket) packet;

            thePacket.yaw = yaw;
            thePacket.pitch = pitch;
        }
    }

    public static void position(Packet<?> packet, double x, double y, double z) {
        if (packet instanceof ServerboundMovePlayerPacket.PositionAndOnGround) {
            final ServerboundMovePlayerPacket.PositionAndOnGround thePacket = (ServerboundMovePlayerPacket.PositionAndOnGround) packet;

            thePacket.x = x != 28000000 ? x : thePacket.x;
            thePacket.y = y != 28000000 ? y : thePacket.y;
            thePacket.z = z != 28000000 ? z : thePacket.z;
        } else if (packet instanceof ServerboundMovePlayerPacket.LookAndOnGround) {
            final ServerboundMovePlayerPacket.LookAndOnGround thePacket = (ServerboundMovePlayerPacket.LookAndOnGround) packet;

            thePacket.x = x != 28000000 ? x : thePacket.x;
            thePacket.y = y != 28000000 ? y : thePacket.y;
            thePacket.z = z != 28000000 ? z : thePacket.z;
        } else if (packet instanceof ServerboundMovePlayerPacket.Full) {
            final ServerboundMovePlayerPacket.Full thePacket = (ServerboundMovePlayerPacket.Full) packet;

            thePacket.x = x != 28000000 ? x : thePacket.x;
            thePacket.y = y != 28000000 ? y : thePacket.y;
            thePacket.z = z != 28000000 ? z : thePacket.z;
        } else if (packet instanceof ServerboundMovePlayerPacket) {
            final ServerboundMovePlayerPacket thePacket = (ServerboundMovePlayerPacket) packet;

            thePacket.x = x != 28000000 ? x : thePacket.x;
            thePacket.y = y != 28000000 ? y : thePacket.y;
            thePacket.z = z != 28000000 ? z : thePacket.z;
        }
    }
}
