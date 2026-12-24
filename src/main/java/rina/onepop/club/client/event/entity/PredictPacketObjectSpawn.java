package rina.onepop.club.client.event.entity;

import rina.onepop.club.api.event.Event;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;

import java.util.UUID;

/**
 * @author SrRina
 * @since 10/05/2021 at 00:12
 **/
public class PredictPacketObjectSpawn extends Event {
    private final int entityId;
    private final UUID uniqueId;
    private final double x;
    private final double y;
    private final double z;
    private final int speedX;
    private final int speedY;
    private final int speedZ;
    private final int pitch;
    private final int yaw;
    private final int type;
    private final int data;

    public PredictPacketObjectSpawn(ClientboundAddEntityPacket packet) {
        this.entityId = packet.getId();
        this.uniqueId = packet.getUUID();
        this.x = packet.getX();
        this.y = packet.getY();
        this.z = packet.getZ();
        this.speedX = (int) (packet.getXa() * 8000.0D);
        this.speedY = (int) (packet.getYa() * 8000.0D);
        this.speedZ = (int) (packet.getZa() * 8000.0D);
        this.pitch = (int) (packet.getXRot() * 256.0F / 360.0F);
        this.yaw = (int) (packet.getYRot() * 256.0F / 360.0F);
        this.type = 0;
        this.data = packet.getData();
    }

    public int getEntityId() {
        return entityId;
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public int getSpeedX() {
        return speedX;
    }

    public int getSpeedY() {
        return speedY;
    }

    public int getSpeedZ() {
        return speedZ;
    }

    public int getPitch() {
        return pitch;
    }

    public int getYaw() {
        return yaw;
    }

    public int getType() {
        return type;
    }

    public int getData() {
        return data;
    }
}
