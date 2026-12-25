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
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Scaffold", tag = "Scaffold", description = "Automatically places a block in your feet.", category = ModuleCategory.PLAYER)
public class ModuleScaffold extends Module {
    private static int getSelectedSlotSafe() { try { java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected"); f.setAccessible(true); return f.getInt(ISLClass.mc.player.getInventory()); } catch (Exception e) { return 0; } }
    private static void setSelectedSlotSafe(int s) { try { java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected"); f.setAccessible(true); f.setInt(ISLClass.mc.player.getInventory(), s); } catch (Exception ignored) {} }

    public static ValueBoolean settingSwing = new ValueBoolean("Swing", "Swing", "Swing hand after placing.", true);
    public static ValueBoolean settingHoldBlock = new ValueBoolean("Hold Block", "HoldBlock", "Only place while holding a block.", false);
    public static ValueBoolean settingKeepY = new ValueBoolean("Keep Y", "KeepY", "Use the Y level from when you started (simple tower-safe behavior).", false);

    private int startY = Integer.MIN_VALUE;

    public ModuleScaffold() {
        this.registry(settingSwing);
        this.registry(settingHoldBlock);
        this.registry(settingKeepY);
    }

    @Override
    public void onEnable() {
        if (ISLClass.mc.player != null) {
            this.startY = (int) Math.floor(ISLClass.mc.player.getY());
        } else {
            this.startY = Integer.MIN_VALUE;
        }
    }

    @Override
    public void onDisable() {
        this.startY = Integer.MIN_VALUE;
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null || ISLClass.mc.gameMode == null) {
            return;
        }

        if (settingKeepY.getValue() && this.startY != Integer.MIN_VALUE && ISLClass.mc.options.keyJump.isDown()) {
            // allow going up when jumping
            this.startY = (int) Math.floor(ISLClass.mc.player.getY());
        }

        BlockPos base = getTargetPos();
        if (base == null) {
            this.status("Idle");
            return;
        }

        if (!canReplace(base)) {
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

        boolean placed = tryPlace(base);
        if (!placed) {
            // try nearby positions around feet for stronger scaffold
            BlockPos[] extras = new BlockPos[] {
                    base.north(), base.south(), base.east(), base.west(),
                    base.north().east(), base.north().west(), base.south().east(), base.south().west()
            };
            for (BlockPos p : extras) {
                if (!canReplace(p)) continue;
                if (tryPlace(p)) { placed = true; break; }
            }
        }

        if (!placed) {
            this.status("NoTarget");
        }

        if (switched) {
            setSelectedSlotSafe(previousSlot);
        }
    }

    private BlockPos getTargetPos() {
        if (ISLClass.mc.player == null) return null;
        double y = ISLClass.mc.player.getY() - 0.5D;
        if (settingKeepY.getValue() && this.startY != Integer.MIN_VALUE) {
            y = Math.min(y, this.startY - 0.5D);
        }
        BlockPos below = BlockPos.containing(ISLClass.mc.player.getX(), y, ISLClass.mc.player.getZ()).below();

        // if moving fast, also consider the block under motion target
        if (canReplace(below)) return below;

        // Try slightly offset positions to catch edges
        double mx = ISLClass.mc.player.getDeltaMovement().x;
        double mz = ISLClass.mc.player.getDeltaMovement().z;
        BlockPos moved = BlockPos.containing(ISLClass.mc.player.getX() + mx, y, ISLClass.mc.player.getZ() + mz).below();
        if (canReplace(moved)) return moved;

        return below;
    }

    private boolean tryPlace(BlockPos targetPos) {
        PlaceTarget target = findPlaceTarget(targetPos);
        if (target == null) return false;

        InteractionResult result = ISLClass.mc.gameMode.useItemOn(ISLClass.mc.player, InteractionHand.MAIN_HAND, target.hit);
        if (result != null && result.consumesAction()) {
            if (settingSwing.getValue()) {
                ISLClass.mc.player.swing(InteractionHand.MAIN_HAND);
            }
            this.status("Placing");
            return true;
        }
        return false;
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

        // Fallback 2: search a bit lower for support
        for (int dy = 2; dy <= 4; dy++) {
            BlockPos down = targetPos.below(dy);
            BlockState st = ISLClass.mc.level.getBlockState(down);
            if (!st.isAir() && !st.getCollisionShape(ISLClass.mc.level, down).isEmpty()) {
                Vec3 hitVec = Vec3.atCenterOf(down).add(0.0D, 0.5D, 0.0D);
                return new PlaceTarget(new BlockHitResult(hitVec, Direction.UP, down, false));
            }
        }

        return null;
    }

    private static class PlaceTarget {
        final BlockHitResult hit;

        private PlaceTarget(BlockHitResult hit) {
            this.hit = hit;
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
