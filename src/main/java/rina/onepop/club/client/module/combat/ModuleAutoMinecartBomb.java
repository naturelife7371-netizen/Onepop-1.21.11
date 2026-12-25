package rina.onepop.club.client.module.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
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

@Registry(name = "Auto-Minecart Bomb", tag = "AutoMinecartBomb", description = "Bombs enemy using Minecart with TNT!", category = ModuleCategory.COMBAT)
public class ModuleAutoMinecartBomb extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Place range.", 5.0f, 1.0f, 6.0f);
    public static ValueBoolean settingAutoPlaceRail = new ValueBoolean("Auto Rail", "AutoRail", "Place a rail if needed.", true);

    public ModuleAutoMinecartBomb() {
        this.registry(settingRange);
        this.registry(settingAutoPlaceRail);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        int cartSlot = findHotbarItem(Items.TNT_MINECART);
        if (cartSlot == -1) return;

        // Find a rail to place minecart on nearby
        BlockPos playerPos = mc.player.blockPosition();
        int r = Math.max(1, settingRange.getValue().intValue());
        BlockPos railPos = null;
        double maxDistSq = settingRange.getValue().floatValue() * settingRange.getValue().floatValue();

        for (int x = -r; x <= r && railPos == null; x++) {
            for (int y = -2; y <= 2 && railPos == null; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos p = playerPos.offset(x, y, z);
                    if (mc.player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) > maxDistSq) continue;
                    if (BlockUtil.getBlock(p) == Blocks.RAIL || BlockUtil.getBlock(p) == Blocks.POWERED_RAIL
                            || BlockUtil.getBlock(p) == Blocks.DETECTOR_RAIL || BlockUtil.getBlock(p) == Blocks.ACTIVATOR_RAIL) {
                        railPos = p;
                        break;
                    }
                }
            }
        }

        if (railPos == null && settingAutoPlaceRail.getValue()) {
            int railSlot = findRailSlot();
            if (railSlot != -1) {
                // place rail on top of a solid block near player
                BlockPos base = playerPos;
                if ((BlockUtil.isAir(base) || BlockUtil.isReplaceable(base)) && !BlockUtil.isAir(base.below()) && !BlockUtil.isReplaceable(base.below())) {
                    PlaceData pd = findPlaceData(base);
                    if (pd != null) {
                        int old = SlotUtil.getCurrentItemSlotHotBar();
                        if (old != railSlot) SlotUtil.setCurrentItem(railSlot);
                        try {
                            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(pd.hitVec, pd.side, pd.neighbor, false));
                            mc.player.swing(InteractionHand.MAIN_HAND);
                        } catch (Throwable ignored) {}
                        if (old != railSlot) SlotUtil.setCurrentItem(old);
                    }
                }
            }
            return;
        }

        if (railPos == null) return;

        // place minecart on rail
        int old = SlotUtil.getCurrentItemSlotHotBar();
        if (old != cartSlot) SlotUtil.setCurrentItem(cartSlot);
        try {
            Vec3 hit = new Vec3(railPos.getX() + 0.5, railPos.getY() + 0.5, railPos.getZ() + 0.5);
            BlockHitResult bhr = new BlockHitResult(hit, Direction.UP, railPos, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, bhr);
            mc.player.swing(InteractionHand.MAIN_HAND);
        } catch (Throwable ignored) {}
        if (old != cartSlot) SlotUtil.setCurrentItem(old);
    }

    private int findRailSlot() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getItem(i);
            if (s == null || s.isEmpty()) continue;
            if (s.getItem() == Items.RAIL || s.getItem() == Items.POWERED_RAIL || s.getItem() == Items.DETECTOR_RAIL || s.getItem() == Items.ACTIVATOR_RAIL) return i;
        }
        return -1;
    }

    private int findHotbarItem(net.minecraft.world.item.Item item) {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getItem(i);
            if (s != null && !s.isEmpty() && s.getItem() == item) return i;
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
