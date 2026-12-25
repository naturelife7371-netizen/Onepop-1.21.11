package rina.onepop.club.client.module.combat.selftrap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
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
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.world.BlockUtil;

import java.util.ArrayList;
import java.util.List;

@Registry(name = "Self Trap", tag = "SelfTrap", description = "Self traps you.", category = ModuleCategory.COMBAT)
public class ModuleSelfTrap extends Module {
    public static ValueBoolean settingDisableOnComplete = new ValueBoolean("Disable On Complete", "DisableOnComplete", "Disables when trap is placed.", true);
    public static ValueNumber settingBlocksPerTick = new ValueNumber("Blocks Per Tick", "BlocksPerTick", "How many blocks to place per update.", 4, 1, 8);
    public static ValueBoolean settingTop = new ValueBoolean("Top", "Top", "Place block on top (above head).", true);

    public ModuleSelfTrap() {
        this.registry(settingDisableOnComplete);
        this.registry(settingBlocksPerTick);
        this.registry(settingTop);
    }

    @Override
    public void onEnable() {
        if (NullUtil.isPlayerWorld()) this.setDisabled();
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        BlockPos feet = mc.player.blockPosition();
        List<BlockPos> targets = getTargets(feet);

        int missing = 0;
        for (BlockPos pos : targets) {
            if (needsPlace(pos)) missing++;
        }
        if (missing == 0) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        int slot = findObsidian();
        if (slot == -1) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        int old = SlotUtil.getCurrentItemSlotHotBar();
        boolean switched = false;
        int placed = 0;
        int limit = Math.max(1, settingBlocksPerTick.getValue().intValue());

        for (BlockPos pos : targets) {
            if (placed >= limit) break;
            if (!needsPlace(pos)) continue;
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

        if (switched && old != slot) {
            SlotUtil.setCurrentItem(old);
        }
    }

    private List<BlockPos> getTargets(BlockPos feet) {
        List<BlockPos> list = new ArrayList<>();
        // around head level (y+1) to block mining out / trap
        list.add(feet.above().north());
        list.add(feet.above().east());
        list.add(feet.above().south());
        list.add(feet.above().west());
        if (settingTop.getValue()) {
            list.add(feet.above(2));
        }
        return list;
    }

    private boolean needsPlace(BlockPos pos) {
        if (mc.level == null) return false;
        if (!(BlockUtil.isAir(pos) || BlockUtil.isReplaceable(pos))) return false;
        AABB box = new AABB(pos);
        List<Entity> entities = mc.level.getEntities((Entity) null, box, e -> e != null && e.isAlive() && !(e instanceof ItemEntity));
        for (Entity e : entities) {
            if (e == mc.player) continue;
            return false;
        }
        return true;
    }

    private int findObsidian() {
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

    private PlaceData findPlaceData(BlockPos target) {
        if (mc.level == null) return null;
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.relative(dir);
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) continue;
            if (BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(neighbor))) continue;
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
            if (BlockUtil.isAir(neighbor) || BlockUtil.isReplaceable(neighbor)) continue;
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
