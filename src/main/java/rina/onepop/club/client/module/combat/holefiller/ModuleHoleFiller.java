package rina.onepop.club.client.module.combat.holefiller;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.api.util.world.BlocksUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Registry(name = "Hole Filler", tag = "HoleFiller", description = "Fills holes.", category = ModuleCategory.COMBAT)
public class ModuleHoleFiller extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Block to fill with.", Mode.OBSIDIAN);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range to scan for holes.", 5.0f, 1.0f, 8.0f);
    public static ValueNumber settingBlocksPerTick = new ValueNumber("Blocks Per Tick", "BlocksPerTick", "Placements per tick.", 2, 1, 8);
    public static ValueBoolean settingDisableOnComplete = new ValueBoolean("Disable On Complete", "DisableOnComplete", "Disable when no holes left to fill.", false);

    public ModuleHoleFiller() {
        this.registry(settingMode);
        this.registry(settingRange);
        this.registry(settingBlocksPerTick);
        this.registry(settingDisableOnComplete);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        int slot = findFillBlock();
        if (slot == -1) return;

        List<BlockPos> holes = findHoles(settingRange.getValue().floatValue());
        if (holes.isEmpty()) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        int old = SlotUtil.getCurrentItemSlotHotBar();
        boolean switched = false;
        int placed = 0;
        int limit = Math.max(1, settingBlocksPerTick.getValue().intValue());

        for (BlockPos pos : holes) {
            if (placed >= limit) break;
            if (!BlockUtil.isAir(pos) && !BlockUtil.isReplaceable(pos)) continue;
            // don't fill if player is inside
            if (mc.player.blockPosition().equals(pos) || mc.player.blockPosition().above().equals(pos)) continue;
            if (isBlockedByEntity(pos)) continue;
            PlaceData data = findPlaceData(pos);
            if (data == null) continue;

            if (!switched) {
                if (old != slot) SlotUtil.setCurrentItem(slot);
                switched = true;
            }
            BlockHitResult hit = new BlockHitResult(data.hitVec, data.side, data.neighbor, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
            mc.player.swing(InteractionHand.MAIN_HAND);
            placed++;
        }

        if (switched && old != slot) SlotUtil.setCurrentItem(old);
    }

    private boolean isBlockedByEntity(BlockPos pos) {
        AABB box = new AABB(pos);
        List<Entity> entities = mc.level.getEntities((Entity) null, box, e -> e != null && e.isAlive() && !(e instanceof ItemEntity));
        for (Entity e : entities) {
            if (e == mc.player) return true;
            return true;
        }
        return false;
    }

    private List<BlockPos> findHoles(float range) {
        List<BlockPos> sphere = BlocksUtil.getSphereList(PositionUtil.toBlockPos(mc.player.position()), range, (int) range, false, true);
        ArrayList<BlockPos> holes = new ArrayList<>();
        for (BlockPos pos : sphere) {
            if (pos == null) continue;
            if (!BlockUtil.isAir(pos)) continue;
            if (!BlockUtil.isAir(pos.above())) continue;
            if (!isSafeFloor(pos.below())) continue;
            if (isSafeSide(pos.north()) && isSafeSide(pos.south()) && isSafeSide(pos.east()) && isSafeSide(pos.west())) {
                holes.add(pos.immutable());
            }
        }
        holes.sort(Comparator.comparingDouble(p -> mc.player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5)));
        return holes;
    }

    private boolean isSafeSide(BlockPos pos) {
        Block b = BlockUtil.getBlock(pos);
        return b == Blocks.OBSIDIAN || b == Blocks.BEDROCK || b == Blocks.ENDER_CHEST || b == Blocks.NETHERITE_BLOCK;
    }

    private boolean isSafeFloor(BlockPos pos) {
        Block b = BlockUtil.getBlock(pos);
        return b == Blocks.OBSIDIAN || b == Blocks.BEDROCK || b == Blocks.ENDER_CHEST || b == Blocks.NETHERITE_BLOCK;
    }

    private int findFillBlock() {
        Mode mode = (Mode) settingMode.getValue();
        if (mode == Mode.WEB) return findHotbarBlock(Blocks.COBWEB);
        if (mode == Mode.OBSIDIAN) return findHotbarBlock(Blocks.OBSIDIAN);
        if (mode == Mode.ENCHEST) return findHotbarBlock(Blocks.ENDER_CHEST);
        // ALL: prefer obsidian then echest then web
        int s = findHotbarBlock(Blocks.OBSIDIAN);
        if (s == -1) s = findHotbarBlock(Blocks.ENDER_CHEST);
        if (s == -1) s = findHotbarBlock(Blocks.COBWEB);
        return s;
    }

    private int findHotbarBlock(Block block) {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack == null || stack.isEmpty()) continue;
            if (stack.getItem() instanceof BlockItem bi && bi.getBlock() == block) return i;
            if (block == Blocks.OBSIDIAN && stack.getItem() == Items.OBSIDIAN) return i;
            if (block == Blocks.COBWEB && stack.getItem() == Items.COBWEB) return i;
            if (block == Blocks.ENDER_CHEST && stack.getItem() == Items.ENDER_CHEST) return i;
        }
        return -1;
    }

    private PlaceData findPlaceData(BlockPos target) {
        if (mc.level == null) return null;
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) continue;
            if (BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(neighbor))) continue;
            Direction side = dir.getOpposite();
            Vec3 hitVec = new Vec3(neighbor.getX() + 0.5 + side.getStepX() * 0.5,
                    neighbor.getY() + 0.5 + side.getStepY() * 0.5,
                    neighbor.getZ() + 0.5 + side.getStepZ() * 0.5);
            return new PlaceData(neighbor, side, hitVec);
        }
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) continue;
            Direction side = dir.getOpposite();
            Vec3 hitVec = new Vec3(neighbor.getX() + 0.5 + side.getStepX() * 0.5,
                    neighbor.getY() + 0.5 + side.getStepY() * 0.5,
                    neighbor.getZ() + 0.5 + side.getStepZ() * 0.5);
            return new PlaceData(neighbor, side, hitVec);
        }
        return null;
    }

    private static class PlaceData {
        public final BlockPos neighbor;
        public final Direction side;
        public final Vec3 hitVec;

        public PlaceData(BlockPos neighbor, Direction side, Vec3 hitVec) {
            this.neighbor = neighbor;
            this.side = side;
            this.hitVec = hitVec;
        }
    }
}
