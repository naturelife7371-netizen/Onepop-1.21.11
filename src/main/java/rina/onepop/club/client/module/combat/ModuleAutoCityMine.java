package rina.onepop.club.client.module.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;

import net.minecraft.world.level.block.Blocks;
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
import rina.onepop.club.api.util.world.BlockUtil;

@Registry(name = "Auto-City Mine", tag = "AutoCityMine", description = "Make you a bot.", category = ModuleCategory.COMBAT)
public class ModuleAutoCityMine extends Module {
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Target range.", 5.0f, 1.0f, 6.0f);
    public static ValueBoolean settingOnlyPickaxe = new ValueBoolean("Only Pickaxe", "OnlyPickaxe", "Only mine when holding a pickaxe.", true);
    public static ValueBoolean settingDisableOnBreak = new ValueBoolean("Disable On Break", "DisableOnBreak", "Disable when city block is broken.", true);

    private BlockPos targetPos = null;

    public ModuleAutoCityMine() {
        this.registry(settingRange);
        this.registry(settingOnlyPickaxe);
        this.registry(settingDisableOnBreak);
    }

    @Override
    public void onDisable() {
        targetPos = null;
        if (mc.options != null) mc.options.keyAttack.setDown(false);
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld()) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;

        if (settingOnlyPickaxe.getValue() && !(mc.player.getMainHandItem().getItem().toString().toLowerCase().contains("pickaxe"))) {
            return;
        }

        Player target = findTarget(settingRange.getValue().floatValue());
        if (target == null) {
            targetPos = null;
            return;
        }

        if (targetPos == null || BlockUtil.isAir(targetPos)) {
            targetPos = findCityBlock(target);
        }

        if (targetPos == null) {
            if (settingDisableOnBreak.getValue()) this.setDisabled();
            return;
        }

        if (BlockUtil.isAir(targetPos)) {
            if (settingDisableOnBreak.getValue()) this.setDisabled();
            targetPos = null;
            return;
        }

        // Start/continue mining
        Direction face = Direction.UP;
        mc.gameMode.startDestroyBlock(targetPos, face);
        mc.gameMode.continueDestroyBlock(targetPos, face);
        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        mc.options.keyAttack.setDown(true);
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

    private BlockPos findCityBlock(Player target) {
        BlockPos feet = EntityUtil.getFlooredEntityPosition(target);
        // Prefer blocks around target's feet level (city block) that expose them
        Direction[] dirs = new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (Direction dir : dirs) {
            BlockPos side = feet.relative(dir);
            if (BlockUtil.isAir(side)) continue;
            if (BlockUtil.getHardness(side) < 0) continue;
            // good if it's obsidian/echest (common city)
            if (BlockUtil.getBlock(side) == Blocks.OBSIDIAN || BlockUtil.getBlock(side) == Blocks.ENDER_CHEST) {
                // ensure outside is air so it makes sense
                BlockPos outside = side.relative(dir);
                if (BlockUtil.isAir(outside) || BlockUtil.isReplaceable(outside)) {
                    return side;
                }
            }
        }
        // fallback: any mineable side
        for (Direction dir : dirs) {
            BlockPos side = feet.relative(dir);
            if (!BlockUtil.isAir(side) && BlockUtil.getHardness(side) >= 0) return side;
        }
        return null;
    }
}
