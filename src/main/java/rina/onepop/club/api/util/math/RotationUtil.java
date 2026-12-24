package rina.onepop.club.api.util.math;

import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.Onepop;
import me.rina.turok.util.TurokMath;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * @author SrRina
 * @since 15/02/2021 at 18:10
 **/
public class RotationUtil {
    public static float[] getPlaceRotation(Vec3 pos) {
        Vec3 eye = EntityUtil.eye(Onepop.MC.player);

        double x = pos.x - eye.x;
        double y = pos.y - eye.y;
        double z = pos.z - eye.z;

        double diff = TurokMath.sqrt(x * x + z * z);

        float yaw = (float) Math.toDegrees(Math.atan2(z, x)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(y, diff));

        return new float[] {
                Onepop.MC.player.getYRot() + Mth.wrapDegrees(yaw - Onepop.MC.player.getYRot()),
                Onepop.MC.player.getXRot() + Mth.wrapDegrees(pitch - Onepop.MC.player.getXRot())
        };
    }

    public static float[] getBreakRotation(Vec3 vec) {
        double dirX = Onepop.MC.player.getX() - vec.x;
        double dirY = Onepop.MC.player.getY() - vec.y;
        double dirZ = Onepop.MC.player.getZ() - vec.z;

        double len = TurokMath.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);

        dirX /= len;
        dirY /= len;
        dirZ /= len;

        float pitch = (float) Math.asin(dirY);
        float yaw = (float) Math.atan2(dirZ, dirX);

        pitch = (float) (pitch * 180.0d / Math.PI);
        yaw = (float) (yaw * 180.0d / Math.PI);

        yaw += 90f;

        return new float[] {
            yaw, pitch
        };
    }
}