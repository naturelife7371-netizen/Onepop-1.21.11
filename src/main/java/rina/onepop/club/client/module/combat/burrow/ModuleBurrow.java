package rina.onepop.club.client.module.combat.burrow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.network.PacketUtil;
import rina.onepop.club.api.util.world.BlockUtil;

@Registry(name="Burrow", tag="Burrow", description="Lags you into a block.", category=ModuleCategory.COMBAT)
public class ModuleBurrow extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Burrow mode.", Mode.JUMP);
    public static ValueBoolean settingDisable = new ValueBoolean("Disable", "Disable", "Disable after attempt.", true);

    public ModuleBurrow(){
        this.registry(settingMode);
        this.registry(settingDisable);
    }

    @Override
    public void onEnable() {
        if (NullUtil.isPlayerWorld()) {
            this.setDisabled();
        }
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        BlockPos pos = mc.player.blockPosition();
        if (!BlockUtil.isAir(pos) && !BlockUtil.isReplaceable(pos)) {
            // already inside a block
            if (settingDisable.getValue()) this.setDisabled();
            return;
        }

        int slot = findObsidian();
        if (slot == -1) {
            if (settingDisable.getValue()) this.setDisabled();
            return;
        }

        PlaceData data = findPlaceData(pos);
        if (data == null) {
            // fallback: click the block below from above
            BlockPos below = pos.below();
            if (!BlockUtil.isAir(below) && !BlockUtil.isReplaceable(below)) {
                data = new PlaceData(below, Direction.UP, new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
            } else {
                if (settingDisable.getValue()) this.setDisabled();
                return;
            }
        }

        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();

        try {
            // fake offset so server allows placement inside our feet
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.41999998688698, z, true, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.7531999805212, z, true, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 1.00133597911214, z, true, false));
            PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 1.16610926093821, z, true, false));

            int old = SlotUtil.getCurrentItemSlotHotBar();
            if (old != slot) SlotUtil.setCurrentItem(slot);

            BlockHitResult hit = new BlockHitResult(data.hitVec, data.side, data.neighbor, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
            mc.player.swing(InteractionHand.MAIN_HAND);

            if (old != slot) SlotUtil.setCurrentItem(old);

            // rubberband/finalize
            Mode mode = (Mode) settingMode.getValue();
            if (mode == Mode.TP) {
                PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, false));
            } else if (mode == Mode.STRICT) {
                PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 1.16610926093821, z, false, false));
                PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 1.0245, z, false, false));
            } else { // JUMP
                PacketUtil.send(new ServerboundMovePlayerPacket.Pos(x, y + 3.0, z, false, false));
            }
            mc.player.setPos(x, y, z);
        } catch (Throwable ignored) {
        }

        if (settingDisable.getValue()) this.setDisabled();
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
