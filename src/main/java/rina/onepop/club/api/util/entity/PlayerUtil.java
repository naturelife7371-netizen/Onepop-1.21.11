package rina.onepop.club.api.util.entity;

import rina.onepop.club.Onepop;
import me.rina.turok.util.TurokMath;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * @author SrRina
 * @since 28/01/2021 at 16:54
 **/
public class PlayerUtil {
    public static BlockPos getBlockPos() {
        return BlockPos.containing(Math.floor(Onepop.MC.player.getX()), Onepop.MC.player.getY(), Math.floor(Onepop.MC.player.getZ()));
    }

    public static Vec3 getVec() {
        return new Vec3(Onepop.MC.player.getX(), Onepop.MC.player.getY(), Onepop.MC.player.getZ());
    }

    /**
     * 0, 1, 2 are position x, y & z;
     *
     * @return position
     */
    public static double[] getPos() {
        return new double[] {
                Onepop.MC.player.getX(), Onepop.MC.player.getY(), Onepop.MC.player.getZ()
        };
    }

    /**
     * 0, 1, 2 are last tick pos x, y & z;
     *
     * @return last tick pos.
     */
    public static double[] getLastTickPos() {
        return new double[] {
                Onepop.MC.player.xo, Onepop.MC.player.yo, Onepop.MC.player.zo
        };
    }

    /**
     * 0, 1, 2 are prev position x, y & z;
     *
     * @return prev position
     */
    public static double[] getPrevPos() {
        return new double[] {
                Onepop.MC.player.xo, Onepop.MC.player.yo, Onepop.MC.player.zo
        };
    }

    /**
     * 0, 1, 2 are motion x, y & z;
     *
     * @return motions movement
     */
    public static double[] getMotion() {
        Vec3 motion = Onepop.MC.player.getDeltaMovement();
        return new double[] {
                motion.x, motion.y, motion.z
        };
    }

    /**
     * 0 is head yaw, 1 yaw player & 2 pitch.
     *
     * @return rotations player
     */
    public static float[] getRotation() {
        return new float[] {Onepop.MC.player.getYRot(), Onepop.MC.player.getXRot()};
    }

    /**
     * Calculate blocks per second.
     *
     * @return blocks per tick
     */
    public static double getBPS() {
        if (Onepop.MC.player == null) {
            return 0.0D;
        }

        double[] prevPosition = getPrevPos();
        double[] position = getPos();

        // Delta values.
        double x = position[0] - prevPosition[0];
        double z = position[2] - prevPosition[2];

        float tickLengthMs = 50.0f;
        try {
            tickLengthMs = Math.max(1.0f, Onepop.MC.getTimer().tickLength);
        } catch (Throwable ignored) {
            // Fallback for mapping differences.
        }

        return TurokMath.sqrt(x * x + z * z) / (tickLengthMs / 1000.0d);
    }

    public static void setPosition(double x, double y, double z) {
        Onepop.MC.player.setPos(x, y, z);
    }

    public static void setYaw(float yaw) {
        Onepop.MC.player.setYRot(yaw);
        Onepop.MC.player.setYHeadRot(yaw);
    }

    public static void setPitch(float pitch) {
        Onepop.MC.player.setXRot(pitch);
    }

    public static Dimension getCurrentDimension() {
        Dimension dimension = null;
        if (Onepop.MC.player == null || Onepop.MC.level == null) {
            return null;
        }

        if (Onepop.MC.level.dimension() == Level.NETHER) {
            dimension = Dimension.NETHER;
        }

        if (Onepop.MC.level.dimension() == Level.OVERWORLD) {
            dimension = Dimension.WORLD;
        }

        if (Onepop.MC.level.dimension() == Level.END) {
            dimension = Dimension.END;
        }

        return dimension;
    }
}