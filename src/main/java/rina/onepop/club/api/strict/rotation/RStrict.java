package rina.onepop.club.api.strict.rotation;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.strict.util.Rotation;
import rina.onepop.club.api.strict.util.StrictVec;

/**
 * @author SrRina
 * @since 06/07/2021 at 19:29
 **/
public class RStrict {
    final static Minecraft mc = Minecraft.getInstance();

    public static Rotation serverRotation = new Rotation(0.0F, 0.0F);

    public static StrictVec faceBlock(BlockPos blockPos) {
        // 1.21 port note: original 1.12 raytrace-based strict facing used removed APIs.
        // Keep a safe fallback so callers compile and can continue with non-strict paths.
        if (blockPos == null || mc.player == null) {
            return null;
        }

        Vec3 eyesPos = new Vec3(mc.player.getX(), mc.player.getBoundingBox().minY + mc.player.getEyeHeight(), mc.player.getZ());
        Vec3 posVec = new Vec3(blockPos.getX() + 0.5D, blockPos.getY() + 0.5D, blockPos.getZ() + 0.5D);
        double diffX = posVec.x - eyesPos.x;
        double diffY = posVec.y - eyesPos.y;
        double diffZ = posVec.z - eyesPos.z;
        double diffXZ = Mth.sqrt((float) (diffX * diffX + diffZ * diffZ));

        Rotation rotation = new Rotation(
                Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F),
                Mth.wrapDegrees((float) -Math.toDegrees(Math.atan2(diffY, diffXZ)))
        );

        return new StrictVec(posVec, rotation);
    }

    public static void setPlayerRotations(float yaw, float pitch, boolean packet) {
        if (mc.player == null) {
            return;
        }

        if (packet) {
            if (mc.player.connection != null) {
                mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(yaw, pitch, mc.player.onGround(), false));
            }
            mc.player.setYRot(yaw);
            mc.player.setYHeadRot(yaw);
        } else {
            mc.player.setYRot(yaw);
            mc.player.setXRot(pitch);
        }
    }

    public static Vec3 getVectorForRotation(Rotation rotation) {
        float yawCos = Mth.cos(-rotation.getYaw() * 0.017453292F - 3.1415927F);
        float yawSin = Mth.sin(-rotation.getYaw() * 0.017453292F - 3.1415927F);
        float pitchCos = -Mth.cos(-rotation.getPitch() * 0.017453292F);
        float pitchSin = Mth.sin(-rotation.getPitch() * 0.017453292F);
        return new Vec3((yawSin * pitchCos), pitchSin, (yawCos * pitchCos));
    }

    public static double getRotationDifference(Rotation rotation) {
        return (serverRotation == null) ? 0.0D : getRotationDifference(rotation, serverRotation);
    }

    public static double getRotationDifference(Rotation a, Rotation b) {
        return Math.hypot(getAngleDifference(a.getYaw(), b.getYaw()), (a.getPitch() - b.getPitch()));
    }

    private static float getAngleDifference(float a, float b) {
        return ((a - b) % 360.0F + 540.0F) % 360.0F - 180.0F;
    }

    public static float[] calculateLookAt(final double px, final double py, final double pz, final Player me) {
        double dirx = me.getX() - px;
        double diry = me.getY() - py;
        double dirz = me.getZ() - pz;
        final double len = Math.sqrt(dirx * dirx + diry * diry + dirz * dirz);
        dirx /= len;
        diry /= len;
        dirz /= len;
        float pitch = (float) Math.asin(diry);
        float yaw = (float) Math.atan2(dirz, dirx);
        pitch = pitch * 180.0F / 3.141592653589793F;
        yaw = yaw * 180.0F / 3.141592653589793F;
        yaw += 90.0F;
        return new float[]{yaw, pitch};
    }
}
