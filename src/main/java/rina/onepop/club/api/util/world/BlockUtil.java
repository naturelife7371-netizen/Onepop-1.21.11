package rina.onepop.club.api.util.world;

import me.rina.turok.util.TurokMath;
import net.minecraft.world.level.block.Block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.Onepop;
import rina.onepop.club.client.manager.world.HoleManager;

import java.util.Arrays;
import java.util.List;

import static rina.onepop.club.client.module.client.anticheat.ModuleAntiCheat.settingNewerVersionAC;

/**
 * @author SrRina
 * @since 08/02/2021 at 14:42
 **/
public class BlockUtil {
    public static float[] ONE_BLOCK_HEIGHT = {
            0.42f, 0.75f
    };

    public static float[] TWO_BLOCKS_HEIGHT = {
            0.4f, 0.75f, 0.5f, 0.41f, 0.83f, 1.16f, 1.41f, 1.57f, 1.58f, 1.42f
    };

    public static float[] THREE_BLOCKS_HEIGHT = {
            0.42f, 0.78f, 0.63f, 0.51f, 0.9f, 1.21f, 1.45f, 1.43f, 1.78f, 1.63f, 1.51f, 1.9f, 2.21f, 2.45f, 2.43f
    };

    public static float[] FOUR_BLOCKS_HEIGHT = {
            0.42f, 0.78f, 0.63f, 0.51f, 0.9f, 1.21f, 1.45f, 1.43f, 1.78f, 1.63f, 1.51f, 1.9f, 2.21f, 2.45f, 2.43f, 2.78f, 2.63f, 2.51f, 2.9f, 3.21f, 3.45f, 3.43f
    };

    public static final BlockPos[] HOLE = new BlockPos[] {
        new BlockPos(1, 0, 0),
        new BlockPos(-1, 0, 0),
        new BlockPos(0, 0, 1),
        new BlockPos(0, 0, -1)
    };

    public static final BlockPos[] FULL_BLOCK_ADD = {
            new BlockPos(0, -1, 0),
            new BlockPos(0, 1, 0),
            new BlockPos(1, 0, 0),
            new BlockPos(-1, 0, 0),
            new BlockPos(0, 0, 1),
            new BlockPos(0, 0, -1)
    };

    public static final List<Block> BLACK_LIST = Arrays.asList(
            Blocks.ENDER_CHEST,
            Blocks.CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.CRAFTING_TABLE,
            Blocks.ANVIL,
            Blocks.BREWING_STAND,
            Blocks.HOPPER,
            Blocks.DROPPER,
            Blocks.DISPENSER,
            Blocks.OAK_TRAPDOOR,
            Blocks.ENCHANTING_TABLE
    );

    public static final List<Block> SHULKER_LIST = Arrays.asList(
            Blocks.WHITE_SHULKER_BOX,
            Blocks.ORANGE_SHULKER_BOX,
            Blocks.MAGENTA_SHULKER_BOX,
            Blocks.LIGHT_BLUE_SHULKER_BOX,
            Blocks.YELLOW_SHULKER_BOX,
            Blocks.LIME_SHULKER_BOX,
            Blocks.PINK_SHULKER_BOX,
            Blocks.GRAY_SHULKER_BOX,
            Blocks.LIGHT_GRAY_SHULKER_BOX,
            Blocks.CYAN_SHULKER_BOX,
            Blocks.PURPLE_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX,
            Blocks.BROWN_SHULKER_BOX,
            Blocks.GREEN_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX,
            Blocks.BLACK_SHULKER_BOX
    );

    public static final List<Block> REPLACEABLE_BLOCKS = Arrays.asList(
        Blocks.WATER,
        Blocks.LAVA,
        Blocks.FIRE,
        Blocks.SHORT_GRASS,
        Blocks.TALL_GRASS,
        Blocks.SNOW,
        Blocks.POWDER_SNOW
    );

    public static final Direction[] MASK_FACING_HOLE = {
            Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH
    };

    public static final Direction[] MASK_FACING_NON_UP = {
        Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN
    };

    /**
     * We create a custom block damage to help at some modules.
     */
    public static class BlockDamage {
        private BlockPos pos;
        private Direction facing;

        public BlockDamage(BlockPos pos, Direction facing) {
            this.pos = pos;
            this.facing = facing;
        }

        public BlockPos getPos() {
            return pos;
        }

        public Direction getFacing() {
            return facing;
        }
    }

    public static boolean isBreakable(BlockPos pos) {
        return !isAir(pos) && getHardness(pos) != -1;
    }

    public static HoleManager.Hole isHole(final BlockPos position) {
        if (!isSafeOrUnsafeExcludingEntity(position, new BlockPos(0, -1, 0)) || !(isAir(position.offset(0, 1, 0)) && isAir(position.offset(0, 2, 0)))) {
            return null;
        }

        HoleManager.Hole hole = null;

        if (isSafeOrUnsafeExcludingEntity(position, BlockUtil.HOLE[0]) &&
            isSafeOrUnsafeExcludingEntity(position, BlockUtil.HOLE[1]) &&
            isSafeOrUnsafeExcludingEntity(position, BlockUtil.HOLE[2]) &&
            isSafeOrUnsafeExcludingEntity(position, HOLE[3])) {

            hole = new HoleManager.Hole(position, getHoleType(position),null);
        } else {
            Direction facing = null;
            boolean found = false;
            boolean newerVersion = settingNewerVersionAC.getValue();

            for (Direction faces : MASK_FACING_HOLE) {
                final BlockPos offset = position.relative(faces);

                if ((!isSafeOrUnsafeExcludingEntity(offset, new BlockPos(0, -1, 0)) || !isAir(offset)) && !found) {
                    continue;
                }

                if (newerVersion && !isAir(offset.offset(0, 1, 0)) && !found) {
                    continue;
                }

                found = true;

                if (isDoubleHoleExcludingEntityByFacing(position, offset, faces) && isDoubleHoleExcludingEntityByFacing(position, position, faces.getOpposite())) {
                    facing = faces;

                    break;
                }
            }

            if (facing != null) {
                hole = new HoleManager.Hole(position, HoleManager.UNSAFE, facing);
            }
        }

        return hole;
    }

    public static boolean isDoubleHoleExcludingEntityByFacing(BlockPos origin, BlockPos added, Direction facing) {
        return (isSafeOrUnsafeExcludingEntityByFacing(added, MASK_FACING_HOLE[0]) || MASK_FACING_HOLE[0] == facing.getOpposite()) &&
               (isSafeOrUnsafeExcludingEntityByFacing(added, MASK_FACING_HOLE[1]) || MASK_FACING_HOLE[1] == facing.getOpposite()) &&
               (isSafeOrUnsafeExcludingEntityByFacing(added, MASK_FACING_HOLE[2]) || MASK_FACING_HOLE[2] == facing.getOpposite()) &&
               (isSafeOrUnsafeExcludingEntityByFacing(added, MASK_FACING_HOLE[3]) || MASK_FACING_HOLE[3] == facing.getOpposite());
    }

    public static boolean isCrystalPlaceableNonExcludingEntity(BlockPos position) {
        final Block block = getBlock(position);

        return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK;
    }

    public static boolean isSafeOrUnsafeExcludingEntity(BlockPos position, BlockPos add) {
        final Block block = getBlock(position.offset(add));

        return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK || block == Blocks.ENDER_CHEST;
    }

    public static boolean isSafeOrUnsafeExcludingEntityByFacing(BlockPos position, Direction add) {
        final Block block = getBlock(position.relative(add));

        return block == Blocks.OBSIDIAN || block == Blocks.BEDROCK || block == Blocks.ENDER_CHEST;
    }

    public static boolean isSafeOrUnsafeExcludingEntitySpecifyBlock(BlockPos position, BlockPos add, Block blockClass) {
        final Block block = getBlock(position.offset(add));

        return block == blockClass;
    }

    public static boolean isSafeOrUnsafeExcludingEntitySpecifyBlockByFacing(BlockPos position, Direction face, Block blockClass) {
        final Block block = getBlock(position.relative(face));

        return block == blockClass;
    }

    public static int getHoleType(BlockPos position) {
        return (
                isSafeOrUnsafeExcludingEntitySpecifyBlock(position, HOLE[0], Blocks.BEDROCK) &&
                isSafeOrUnsafeExcludingEntitySpecifyBlock(position, HOLE[1], Blocks.BEDROCK) &&
                isSafeOrUnsafeExcludingEntitySpecifyBlock(position, HOLE[2], Blocks.BEDROCK) &&
                isSafeOrUnsafeExcludingEntitySpecifyBlock(position, HOLE[3], Blocks.BEDROCK)) ? HoleManager.SAFE : HoleManager.UNSAFE;
    }

    /**
     * Verify if an position in world is placeable
     *
     * @param position Position to verify
     * @return True if is placeable with no entity, else False
     */
    public static boolean isPlaceableExcludingBlackListAndEntity(BlockPos position) {
        boolean yes = false;

        for (Direction faces : Direction.values()) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset)) {
                yes = true;

                break;
            }
        }

        return yes;
    }

    public static boolean isReplaceableAndNotLiquid(BlockPos pos) {
        final BlockState state = getState(pos);

        return canBeReplaced(state, pos) && state.getFluidState().isEmpty();
    }

    public static boolean isReplaceable(BlockPos pos) {
        final BlockState state = getState(pos);

        return canBeReplaced(state, pos);
    }

    private static boolean canBeReplaced(BlockState state, BlockPos pos) {
        if (state.isAir()) return true;
        try {
            if (Onepop.MC.level != null) {
                net.minecraft.world.item.context.BlockPlaceContext ctx =
                        new net.minecraft.world.item.context.DirectionalPlaceContext(
                                Onepop.MC.level, pos, Direction.DOWN, net.minecraft.world.item.ItemStack.EMPTY, Direction.UP);
                return state.canBeReplaced(ctx);
            }
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Method m = state.getClass().getMethod("canBeReplaced");
            Object r = m.invoke(state);
            return r instanceof Boolean b && b;
        } catch (Throwable ignored) {
        }
        return REPLACEABLE_BLOCKS.contains(state.getBlock()) || !state.getFluidState().isEmpty();
    }

    public static boolean isPlaceableExcludingEntity(BlockPos position) {
        boolean yes = false;

        for (Direction faces : Direction.values()) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset) && !BLACK_LIST.contains(getBlock(offset))) {
                yes = true;

                break;
            }
        }

        return yes;
    }

    public static boolean isPlaceableExcludingBlackList(BlockPos position) {
        boolean yes = false;

        for (Direction faces : Direction.values()) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset)) {
                yes = true;

                break;
            }
        }

        return yes && !isEntityOver(position);
    }

    public static boolean isPlaceable(BlockPos position) {
        boolean yes = false;

        for (Direction faces : Direction.values()) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset) && !BLACK_LIST.contains(getBlock(offset))) {
                yes = true;

                break;
            }
        }

        return yes && !isEntityOver(position);
    }

    public static boolean isPlaceableExcludingBlackListCustomMask(BlockPos position, Direction[] mask) {
        boolean yes = false;

        for (Direction faces : mask) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset)) {
                yes = true;

                break;
            }
        }

        return yes && !isEntityOver(position);
    }

    public static boolean isPlaceableExcludingBlackListCustomMask(BlockPos position, BlockPos[] mask) {
        boolean yes = false;

        for (BlockPos add : mask) {
            BlockPos added = position.offset(add);

            if (!isAir(added)) {
                yes = true;

                break;
            }
        }

        return yes && !isEntityOver(position);
    }

    public static boolean isPlaceableCustomMask(BlockPos position, Direction[] mask) {
        boolean yes = false;

        for (Direction faces : mask) {
            BlockPos offset = position.relative(faces);

            if (!isAir(offset)) {
                yes = true;

                break;
            }
        }

        return yes;
    }

    public static boolean isPlaceableCustomMask(BlockPos position, BlockPos[] mask) {
        boolean yes = false;

        for (BlockPos add : mask) {
            BlockPos added = position.offset(add);

            if (!isAir(added) && !BLACK_LIST.contains(getBlock(added))) {
                yes = true;

                break;
            }
        }

        return yes && !isEntityOver(position);
    }

    public static boolean isEntityOver(BlockPos pos) {
        final List<Entity> sizeOne = Onepop.MC.level.getEntitiesOfClass(Entity.class, new AABB(pos));

        boolean isOver = false;

        if (sizeOne.isEmpty()) {
            return false;
        }

        for (final Object entity : sizeOne) {
            if (!(entity instanceof ItemEntity)) {
                isOver = true;

                break;
            }
        }

        final List<Entity> sizeTwo = Onepop.MC.level.getEntitiesOfClass(Entity.class, new AABB(pos.above()));

        if (sizeTwo.isEmpty()) {
            return false;
        }

        for (final Object entity : sizeTwo) {
            if (!(entity instanceof ItemEntity)) {
                isOver = true;

                break;
            }
        }

        return isOver;
    }

    public static Direction getBedPlaceableFaces(BlockPos pos, boolean airPlace) {
        final Block blockMain = getBlock(pos);
        final Block blockMainUp = getBlock(pos.above());

        final boolean bed = blockMainUp == Blocks.RED_BED;

        if ((blockMainUp != Blocks.AIR && !bed) || isReplaceable(pos) || isReplaceable(pos.above()) || BLACK_LIST.contains(blockMain) || BLACK_LIST.contains(blockMainUp)) {
            return null;
        }

        Direction facing = null;

        for (Direction faces : Direction.values()) {
            if (faces == Direction.UP || faces == Direction.DOWN) {
                continue;
            }

            final BlockPos offset = pos.relative(faces);

            final Block blockOffset = getBlock(offset);
            final Block blockOffsetUp = getBlock(offset.above());

            if (blockOffsetUp == Blocks.RED_BED && bed) {
                return faces;
            }

            if (bed) {
                continue;
            }

            if (BLACK_LIST.contains(blockOffset) || BLACK_LIST.contains(blockOffsetUp)) {
                continue;
            }

            if (((blockOffset == Blocks.AIR || blockOffset == Blocks.RED_BED) && !airPlace) || isReplaceable(offset)) {
                continue;
            }

            if ((blockOffsetUp != Blocks.AIR && !!getState(offset.above()).getFluidState().isEmpty()) || getBlock(offset.above()) == Blocks.FIRE) {
                continue;
            }

            facing = faces;

            break;
        }

        return facing;
    }
    
    public static Block getBlock(BlockPos pos) {
        return Onepop.MC.level.getBlockState(pos).getBlock();
    }

    /**
     * For all air blocks type, the tall grass and snow is considered air.
     *
     * @param pos
     * @return
     */
    public static boolean isAir(BlockPos pos) {
        BlockState state = Onepop.MC.level.getBlockState(pos);

        return state.isAir() || canBeReplaced(state, pos);
    }

    public static boolean isUnbreakable(BlockPos pos) {
        BlockState blockState = Onepop.MC.level.getBlockState(pos);

        return getState(pos).getDestroySpeed(Onepop.MC.level, pos) < 0;
    }

    public static float getHardness(BlockPos pos) {
        BlockState blockState = Onepop.MC.level.getBlockState(pos);

        return blockState.getDestroySpeed(Onepop.MC.level, pos);
    }

    public static BlockState getState(BlockPos pos) {
        return Onepop.MC.level.getBlockState(pos);
    }

    public static int getDistanceI(BlockPos pos, Entity entity) {
        int x = (int) (pos.getX() - entity.getX());
        int y = (int) (pos.getY() - entity.getY());
        int z = (int) (pos.getZ() - entity.getZ());

        return TurokMath.sqrt(x * x + y * y + z * z);
    }

    public static double getDistanceD(BlockPos pos, Entity entity) {
        double x = (pos.getX() - entity.getX());
        double y = (pos.getY() - entity.getY());
        double z = (pos.getZ() - entity.getZ());

        return TurokMath.sqrt(x * x + y * y + z * z);
    }

    public static Direction getSideFacing(BlockPos pos, LivingEntity entityLivingBase) {
        return Direction.orderedByNearest(entityLivingBase)[0];
    }

    public static Direction getPlaceableFacing(BlockPos position) {
        Direction facing  = null;

        boolean flag = false;

        for (Direction faces : Direction.values()) {
            if (faces == Direction.UP) {
                continue;
            }

            final BlockPos offset = position.relative(faces);

            if (BlockUtil.isAir(offset)) {
                continue;
            }

            facing = faces;

            if (BLACK_LIST.contains(BlockUtil.getBlock(offset))) {
                flag = true;
            } else {
                if (flag) {
                    break;
                }
            }

        }

        return facing;
    }

    public static Direction getFacing(BlockPos pos, LivingEntity entityLivingBase) {
        Vec3 eye = entityLivingBase.getEyePosition(1.0f);

        float x = (float) eye.x - (pos.getX() + 0.5f);
        float y = (float) eye.y - (pos.getY() + 0.5f);
        float z = (float) eye.z - (pos.getZ() + 0.5f);

        return Direction.getApproximateNearest(x, y, z);
    }
}






