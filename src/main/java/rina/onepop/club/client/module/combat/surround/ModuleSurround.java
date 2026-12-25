package rina.onepop.club.client.module.combat.surround;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.world.BlockUtil;

import java.util.ArrayList;
import java.util.List;

@Registry(name = "Surround", tag = "Surround", description = "Automatically places block around of you.", category = ModuleCategory.COMBAT)
public class ModuleSurround extends Module {
    public static ValueBoolean settingFull = new ValueBoolean("Full", "Full", "Places 8 blocks around you instead of 4.", false);
    public static ValueBoolean settingDisableOnComplete = new ValueBoolean("Disable On Complete", "DisableOnComplete", "Disables when surround is already placed.", true);
    public static ValueNumber settingBlocksPerTick = new ValueNumber("Blocks Per Tick", "BlocksPerTick", "How many blocks to place per update.", 4, 1, 8);

    public ModuleSurround() {
        this.registry(settingFull);
        this.registry(settingDisableOnComplete);
        this.registry(settingBlocksPerTick);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.level == null) {
            this.setDisabled();
        }
    }

    public void onUpdate() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return;
        }

        final BlockPos feet = mc.player.blockPosition();
        final List<BlockPos> targets = this.getTargets(feet, settingFull.getValue());

        int missing = 0;
        for (BlockPos pos : targets) {
            if (this.needsPlace(pos)) {
                missing++;
            }
        }

        if (missing == 0) {
            if (settingDisableOnComplete.getValue()) {
                this.setDisabled();
            }
            return;
        }

        int obsidianSlot = this.findObsidianHotbar();
        if (obsidianSlot == -1) {
            if (settingDisableOnComplete.getValue()) {
                this.setDisabled();
            }
            return;
        }

        int oldSlot = SlotUtil.getCurrentItemSlotHotBar();
        boolean switched = false;

        int placed = 0;
        int limit = settingBlocksPerTick.getValue().intValue();
        if (limit < 1) limit = 1;

        for (BlockPos pos : targets) {
            if (placed >= limit) {
                break;
            }

            if (!this.needsPlace(pos)) {
                continue;
            }

            PlaceData data = this.findPlaceData(pos);
            if (data == null) {
                continue;
            }

            if (!switched) {
                if (oldSlot != obsidianSlot) {
                    SlotUtil.setCurrentItem(obsidianSlot);
                }
                switched = true;
            }

            BlockHitResult hit = new BlockHitResult(data.hitVec, data.side, data.neighbor, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
            mc.player.swing(InteractionHand.MAIN_HAND);
            placed++;
        }

        if (switched && oldSlot != obsidianSlot) {
            SlotUtil.setCurrentItem(oldSlot);
        }
    }

    private boolean needsPlace(BlockPos pos) {
        if (mc.level == null) return false;
        if (!BlockUtil.isAir(pos) && !BlockUtil.isReplaceable(pos)) {
            return false;
        }
        // don't place if a living/blocking entity occupies the space
        AABB box = new AABB(pos);
        List<Entity> entities = mc.level.getEntities((Entity) null, box, e -> e != null && e.isAlive() && !(e instanceof ItemEntity) && !(e instanceof PrimedTnt));
        if (!entities.isEmpty()) {
            // allow if only self somehow? (shouldn't happen for surround)
            for (Entity e : entities) {
                if (e == mc.player) continue;
                return false;
            }
        }
        return true;
    }

    private int findObsidianHotbar() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack == null || stack.isEmpty()) continue;
            if (stack.getItem() == Items.OBSIDIAN || (stack.getItem() instanceof BlockItem && ((BlockItem) stack.getItem()).getBlock() == net.minecraft.world.level.block.Blocks.OBSIDIAN)) {
                return i;
            }
        }
        return -1;
    }

    private List<BlockPos> getTargets(BlockPos feet, boolean full) {
        List<BlockPos> list = new ArrayList<>();
        // 4 cardinal
        list.add(feet.north());
        list.add(feet.south());
        list.add(feet.east());
        list.add(feet.west());

        if (full) {
            list.add(feet.north().east());
            list.add(feet.north().west());
            list.add(feet.south().east());
            list.add(feet.south().west());
        }

        return list;
    }

    private PlaceData findPlaceData(BlockPos target) {
        if (mc.level == null) return null;

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) {
                continue;
            }
            if (BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(neighbor))) {
                continue;
            }

            Direction side = dir.getOpposite();
            Vec3 hitVec = new Vec3(
                    neighbor.getX() + 0.5 + side.getStepX() * 0.5,
                    neighbor.getY() + 0.5 + side.getStepY() * 0.5,
                    neighbor.getZ() + 0.5 + side.getStepZ() * 0.5
            );
            return new PlaceData(neighbor, side, hitVec);
        }

        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) {
                continue;
            }
            Direction side = dir.getOpposite();
            Vec3 hitVec = new Vec3(
                    neighbor.getX() + 0.5 + side.getStepX() * 0.5,
                    neighbor.getY() + 0.5 + side.getStepY() * 0.5,
                    neighbor.getZ() + 0.5 + side.getStepZ() * 0.5
            );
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
