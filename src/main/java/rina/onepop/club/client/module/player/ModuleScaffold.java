package rina.onepop.club.client.module.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.util.client.NullUtil;

@Registry(name = "Scaffold", tag = "Scaffold", description = "Automatically places a block in your feet.", category = ModuleCategory.PLAYER)
public class ModuleScaffold extends Module {
    private static int getSelectedSlotSafe() { try { java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected"); f.setAccessible(true); return f.getInt(ISLClass.mc.player.getInventory()); } catch (Exception e) { return 0; } }
    private static void setSelectedSlotSafe(int s) { try { java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected"); f.setAccessible(true); f.setInt(ISLClass.mc.player.getInventory(), s); } catch (Exception ignored) {} }

    public static ValueBoolean settingSwing = new ValueBoolean("Swing", "Swing", "Swing hand after placing.", true);
    public static ValueBoolean settingHoldBlock = new ValueBoolean("Hold Block", "HoldBlock", "Only place while holding a block.", false);

    public ModuleScaffold() {}

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null || ISLClass.mc.gameMode == null) {
            return;
        }

        BlockPos below = BlockPos.containing(ISLClass.mc.player.getX(), ISLClass.mc.player.getY() - 0.5D, ISLClass.mc.player.getZ()).below();
        if (!canReplace(below)) {
            this.status("Idle");
            return;
        }

        int slot = findBlockSlot();
        if (slot == -1) {
            this.status("NoBlock");
            return;
        }

        if (settingHoldBlock.getValue() && !(ISLClass.mc.player.getMainHandItem().getItem() instanceof BlockItem)) {
            this.status("HoldBlock");
            return;
        }

        int previousSlot = getSelectedSlotSafe();
        boolean switched = false;
        if (getSelectedSlotSafe() != slot) {
            setSelectedSlotSafe(slot);
            switched = true;
        }

        PlaceTarget target = findPlaceTarget(below);
        if (target == null) {
            if (switched) {
                setSelectedSlotSafe(previousSlot);
            }
            this.status("NoTarget");
            return;
        }

        InteractionResult result = ISLClass.mc.gameMode.useItemOn(ISLClass.mc.player, InteractionHand.MAIN_HAND, target.hit);
        if (result != null && result.consumesAction()) {
            if (settingSwing.getValue()) {
                ISLClass.mc.player.swing(InteractionHand.MAIN_HAND);
            }
            this.status("Placing");
        } else {
            this.status("Idle");
        }

        if (switched) {
            setSelectedSlotSafe(previousSlot);
        }
    }

    private int findBlockSlot() {
        if (ISLClass.mc.player == null) return -1;

        ItemStack main = ISLClass.mc.player.getMainHandItem();
        if (main.getItem() instanceof BlockItem) {
            return getSelectedSlotSafe();
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = ISLClass.mc.player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
                return i;
            }
        }

        return -1;
    }

    private boolean canReplace(BlockPos pos) {
        if (ISLClass.mc.level == null) return false;
        BlockState state = ISLClass.mc.level.getBlockState(pos);
        return state.isAir() || state.getCollisionShape(ISLClass.mc.level, pos).isEmpty();
    }

    private PlaceTarget findPlaceTarget(BlockPos targetPos) {
        if (ISLClass.mc.level == null) return null;

        // Try to place against a neighbor of the target air block.
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = targetPos.relative(direction);
            BlockState neighborState = ISLClass.mc.level.getBlockState(neighbor);
            if (neighborState.isAir()) {
                continue;
            }
            // Skip replaceable/empty-collision neighbors as support.
            if (neighborState.getCollisionShape(ISLClass.mc.level, neighbor).isEmpty()) {
                continue;
            }

            Direction face = direction.getOpposite();
            Vec3 hitVec = Vec3.atCenterOf(neighbor).add(
                    face.getStepX() * 0.5D,
                    face.getStepY() * 0.5D,
                    face.getStepZ() * 0.5D
            );

            BlockHitResult hit = new BlockHitResult(hitVec, face, neighbor, false);
            return new PlaceTarget(hit);
        }

        // Fallback: place on top of block two blocks below (common downward scaffold case)
        BlockPos belowNeighbor = targetPos.below();
        BlockState belowState = ISLClass.mc.level.getBlockState(belowNeighbor);
        if (!belowState.isAir() && !belowState.getCollisionShape(ISLClass.mc.level, belowNeighbor).isEmpty()) {
            Vec3 hitVec = Vec3.atCenterOf(belowNeighbor).add(0.0D, 0.5D, 0.0D);
            BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, belowNeighbor, false);
            return new PlaceTarget(hit);
        }

        return null;
    }

    private static class PlaceTarget {
        final BlockHitResult hit;

        private PlaceTarget(BlockHitResult hit) {
            this.hit = hit;
        }
    }
}
