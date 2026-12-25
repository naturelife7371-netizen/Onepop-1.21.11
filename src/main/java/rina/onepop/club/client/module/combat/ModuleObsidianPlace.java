package rina.onepop.club.client.module.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.world.BlockUtil;

@Registry(name = "Obsidian Place", tag = "ObsidianPlace", description = "Automatically places obsidian to target.", category = ModuleCategory.COMBAT)
public class ModuleObsidianPlace extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Target range.", 5.0f, 1.0f, 8.0f);
    public static ValueBoolean settingFeet = new ValueBoolean("Feet", "Feet", "Place at target feet.", true);
    public static ValueBoolean settingHead = new ValueBoolean("Head", "Head", "Place at target head.", false);
    public static ValueBoolean settingDisableOnComplete = new ValueBoolean("Disable On Complete", "DisableOnComplete", "Disable when placed.", false);

    public ModuleObsidianPlace() {
        this.registry(settingRange);
        this.registry(settingFeet);
        this.registry(settingHead);
        this.registry(settingDisableOnComplete);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        Player target = findTarget(settingRange.getValue().floatValue());
        if (target == null) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        BlockPos feet = EntityUtil.getFlooredEntityPosition(target);
        BlockPos head = feet.above();

        boolean needFeet = settingFeet.getValue() && needsPlace(feet);
        boolean needHead = settingHead.getValue() && needsPlace(head);
        if (!needFeet && !needHead) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        int slot = findObsidian();
        if (slot == -1) return;

        int old = SlotUtil.getCurrentItemSlotHotBar();
        boolean switched = false;
        if (needFeet) switched = placeAt(feet, slot, old, switched);
        if (needHead) switched = placeAt(head, slot, old, switched) || switched;
        if (switched && old != slot) SlotUtil.setCurrentItem(old);
    }

    private Player findTarget(float range) {
        Player best = null;
        double bestDist = range * range;
        for (Player p : mc.level.players()) {
            if (p == null || p == mc.player) continue;
            if (!p.isAlive() || p.isRemoved()) continue;
            Social s = SocialManager.get(p.getName().getString());
            if (s != null && s.getType() == SocialType.FRIEND) continue;
            double d = mc.player.distanceToSqr(p);
            if (d <= bestDist) { bestDist = d; best = p; }
        }
        return best;
    }

    private boolean placeAt(BlockPos pos, int slot, int old, boolean switched) {
        PlaceData data = findPlaceData(pos);
        if (data == null) return switched;
        try {
            if (!switched) {
                if (old != slot) SlotUtil.setCurrentItem(slot);
                switched = true;
            }
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(data.hitVec, data.side, data.neighbor, false));
            mc.player.swing(InteractionHand.MAIN_HAND);
        } catch (Throwable ignored) {}
        return switched;
    }

    private boolean needsPlace(BlockPos pos) {
        if (mc.level == null) return false;
        return BlockUtil.isAir(pos) || BlockUtil.isReplaceable(pos);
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
