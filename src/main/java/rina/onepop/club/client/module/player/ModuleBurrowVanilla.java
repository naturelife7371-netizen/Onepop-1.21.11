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
import rina.onepop.club.api.util.client.NullUtil;

import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;
@Registry(name = "Burrow Vanilla", tag = "BurrowVanilla", description = "Vanilla burrow using anvil, sand...", category = ModuleCategory.PLAYER)
public class ModuleBurrowVanilla extends Module {
    public ModuleBurrowVanilla() {}

    @Override
    public void onEnable() {
        // Attempt once on enable, then disable.
        tryBurrow();
        this.setDisabled();
    }

    public void onUpdate() {
        // Best-effort fallback if module was enabled by a system that doesn't call onEnable as expected.
        tryBurrow();
        this.setDisabled();
    }

    private void tryBurrow() {
        if (NullUtil.isPlayerWorld() || ISLClass.mc.player == null || ISLClass.mc.level == null || ISLClass.mc.gameMode == null) {
            return;
        }

        BlockPos target = ISLClass.mc.player.blockPosition();
        BlockState current = ISLClass.mc.level.getBlockState(target);
        if (!current.getCollisionShape(ISLClass.mc.level, target).isEmpty()) {
            this.status("Blocked");
            return;
        }

        int slot = findBlockSlot();
        if (slot == -1) {
            this.status("NoBlock");
            return;
        }

        int prev = getSelectedSlotSafe();
        boolean switched = false;
        if (prev != slot) {
            setSelectedSlotSafe(slot);
            switched = true;
        }

        try {
            // Simple placement: click the block below the target position from above.
            BlockPos below = target.below();
            BlockState belowState = ISLClass.mc.level.getBlockState(below);
            if (belowState.getCollisionShape(ISLClass.mc.level, below).isEmpty()) {
                this.status("NoSupport");
                return;
            }

            Vec3 hitVec = Vec3.atCenterOf(below).add(0.0D, 0.5D, 0.0D);
            BlockHitResult hit = new BlockHitResult(hitVec, Direction.UP, below, false);
            InteractionResult result = ISLClass.mc.gameMode.useItemOn(ISLClass.mc.player, InteractionHand.MAIN_HAND, hit);
            if (result != null && result.consumesAction()) {
                ISLClass.mc.player.swing(InteractionHand.MAIN_HAND);
                this.status("Placed");
            } else {
                this.status("Failed");
            }
        } finally {
            if (switched) {
                setSelectedSlotSafe(prev);
            }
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

    private static int getSelectedSlotSafe() {
        try {
            java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected");
            f.setAccessible(true);
            return f.getInt(ISLClass.mc.player.getInventory());
        } catch (Exception e) {
            return 0;
        }
    }

    private static void setSelectedSlotSafe(int s) {
        try {
            java.lang.reflect.Field f = net.minecraft.world.entity.player.Inventory.class.getDeclaredField("selected");
            f.setAccessible(true);
            f.setInt(ISLClass.mc.player.getInventory(), s);
        } catch (Exception ignored) {
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
