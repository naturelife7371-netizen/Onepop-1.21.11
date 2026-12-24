package rina.onepop.club.api.util.world;

import rina.onepop.club.Onepop;
import rina.onepop.club.api.util.math.PositionUtil;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * @author SrRina
 * @since 28/01/2021 at 16:46
 **/
public class BlocksUtil {
    public static final BlockPos[] BURROW = {
            new BlockPos(0, 0, 0),
            new BlockPos(1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, -1),
            new BlockPos(0, 0, 0),
            new BlockPos(1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, -1)
    };

    public static final BlockPos[] SURROUND = {
            new BlockPos(0, -1, 0),
            new BlockPos(1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, -1)
    };

    public static final BlockPos[] FULL_SURROUND = {
            new BlockPos(0, -1, 0),
            new BlockPos(1, -1, 0),
            new BlockPos(0, -1, 1),
            new BlockPos(-1, -1, 0),
            new BlockPos(0, -1, -1),

            new BlockPos(1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, -1)
    };

    public static List<BlockPos> getSphereList(final float range) {
        final BlockPos selfPos = BlockPos.containing(Onepop.MC.player.getX(), Onepop.MC.player.getY(), Onepop.MC.player.getZ());
        final List<BlockPos> sphereList = new ArrayList<>();

        for (int x = (int) (selfPos.getX() - range); x <= selfPos.getX() + range; x++) {
            for (int z = (int) (selfPos.getZ() - range); z <= selfPos.getZ() + range; z++) {
                for (int y = (int) (selfPos.getY() - range); y <= selfPos.getY() + range; y++) {
                    double dist = (selfPos.getX() - x) * (selfPos.getX() - x) + (selfPos.getZ() - z) * (selfPos.getZ() - z) + (selfPos.getY() - y) * (selfPos.getY() - y);
                    if (dist < range * range) {
                        sphereList.add(new BlockPos(x, y, z));
                    }
                }
            }
        }

        return sphereList;
    }

    public static List<BlockPos> getSphereList(BlockPos blockPos, float r, int h, boolean hollow, boolean sphere) {
        List<BlockPos> sphereList = new ArrayList<>();

        int cx = blockPos.getX();
        int cy = blockPos.getY();
        int cz = blockPos.getZ();

        for (int x = cx - (int) r; x <= cx + r; ++x) {
            for (int z = cz - (int) r; z <= cz + r; ++z) {
                for (int y = sphere ? (cy - (int) r) : cy; y < (sphere ? (cy + r) : ((float) (cy + h))); ++y) {
                    double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? ((cy - y) * (cy - y)) : 0);
                    if (dist < r * r && (!hollow || dist >= (r - 1.0f) * (r - 1.0f))) {
                        sphereList.add(new BlockPos(x, y, z));
                    }
                }
            }
        }

        return sphereList;
    }

    public static boolean contains(BlockPos position, BlockPos[] list) {
        for (BlockPos positions : list) {
            if (PositionUtil.collideBlockPos(positions, position)) {
                return true;
            }
        }

        return false;
    }
}
