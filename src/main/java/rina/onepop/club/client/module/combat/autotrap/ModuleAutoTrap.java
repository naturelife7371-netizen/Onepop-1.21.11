package rina.onepop.club.client.module.combat.autotrap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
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
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.world.BlockUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Registry(name = "Auto-Trap", tag = "AutoTrap", description = "Automatically places block to trap a player!", category = ModuleCategory.COMBAT)
public class ModuleAutoTrap extends Module {
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Trap mode.", Mode.NORMAL);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Target range.", 5.0f, 1.0f, 8.0f);
    public static ValueNumber settingBlocksPerTick = new ValueNumber("Blocks Per Tick", "BlocksPerTick", "How many blocks to place per update.", 4, 1, 8);
    public static ValueBoolean settingDisableOnComplete = new ValueBoolean("Disable On Complete", "DisableOnComplete", "Disable when target is trapped.", false);
    public static ValueBoolean settingTop = new ValueBoolean("Top", "Top", "Place top block.", true);

    public ModuleAutoTrap() {
        this.registry(settingMode);
        this.registry(settingRange);
        this.registry(settingBlocksPerTick);
        this.registry(settingDisableOnComplete);
        this.registry(settingTop);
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
        List<BlockPos> targets = getTargets(feet);

        int missing = 0;
        for (BlockPos pos : targets) if (needsPlace(pos)) missing++;
        if (missing == 0) {
            if (settingDisableOnComplete.getValue()) this.setDisabled();
            return;
        }

        int slot = findObsidian();
        if (slot == -1) return;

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
            if (d <= bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    private List<BlockPos> getTargets(BlockPos feet) {
        List<BlockPos> list = new ArrayList<>();
        // surround at feet level (helps placement/support)
        list.add(feet.north());
        list.add(feet.south());
        list.add(feet.east());
        list.add(feet.west());
        // around head
        list.add(feet.above().north());
        list.add(feet.above().east());
        list.add(feet.above().south());
        list.add(feet.above().west());
        if (settingTop.getValue()) {
            list.add(feet.above(2));
        }

        // place lower/support blocks first
        list.sort(Comparator.comparingInt(BlockPos::getY));
        return list;
    }

    private boolean needsPlace(BlockPos pos) {
        if (mc.level == null) return false;
        if (!(BlockUtil.isAir(pos) || BlockUtil.isReplaceable(pos))) return false;
        AABB box = new AABB(pos);
        List<Entity> entities = mc.level.getEntities((Entity) null, box, e -> e != null && e.isAlive() && !(e instanceof ItemEntity));
        for (Entity e : entities) {
            if (e instanceof Player) continue; // target may be inside; still attempt? better skip if blocking
            return false;
        }
        // if a player occupies (target), allow placing only if not the local player and block is replaceable
        for (Entity e : entities) {
            if (e == mc.player) return false;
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
