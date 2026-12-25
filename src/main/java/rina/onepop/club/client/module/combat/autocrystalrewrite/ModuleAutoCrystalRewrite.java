package rina.onepop.club.client.module.combat.autocrystalrewrite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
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

import java.util.Comparator;
import java.util.List;

@Registry(name = "Auto-Crystal Rewrite", tag = "AutoCrystalRewrite", description = "Add crystals on feet of enemy & explode them!", category = ModuleCategory.COMBAT)
public class ModuleAutoCrystalRewrite extends Module {
    public static ModuleAutoCrystalRewrite INSTANCE;

    public static ValueBoolean settingPlace = new ValueBoolean("Place", "Place", "Place crystals", true);
    public static ValueBoolean settingBreak = new ValueBoolean("Break", "Break", "Break crystals", true);
    public static ValueBoolean settingAutoSwitch = new ValueBoolean("Auto Switch", "AutoSwitch", "Switch to crystal", true);
    public static ValueBoolean settingSilent = new ValueBoolean("Silent Switch", "SilentSwitch", "Silent switch", true);
    public static ValueBoolean settingGrim = new ValueBoolean("Grim", "Grim", "Grim-friendly pacing", true);
    public static ValueBoolean setting1_13 = new ValueBoolean("1.13+", "1_13", "Allow place through blocks (1.13+)", false);
    public static ValueBoolean settingFacePlace = new ValueBoolean("FacePlace", "FacePlace", "Faceplace low HP targets", true);
    public static ValueNumber settingFaceHP = new ValueNumber("Face HP", "FaceHP", "Faceplace HP", 8.0, 0.0, 36.0);
    public static ValueNumber settingRange = new ValueNumber("Range", "Range", "Range", 5.0, 1.0, 6.5);
    public static ValueNumber settingPlaceRange = new ValueNumber("Place Range", "PlaceRange", "Place range", 5.0, 1.0, 6.5);
    public static ValueNumber settingMinDamage = new ValueNumber("Min Damage", "MinDamage", "Minimum target damage", 6.0, 0.0, 36.0);
    public static ValueNumber settingMaxSelf = new ValueNumber("Max Self", "MaxSelf", "Max self damage", 8.0, 0.0, 36.0);
    public static ValueNumber settingPlaceDelay = new ValueNumber("Place Delay", "PlaceDelay", "Ticks", 0, 0, 10);
    public static ValueNumber settingBreakDelay = new ValueNumber("Break Delay", "BreakDelay", "Ticks", 0, 0, 10);
    public static ValueNumber settingTargetRange = new ValueNumber("Target Range", "TargetRange", "Target range", 12.0, 4.0, 20.0);

    private int placeTicks;
    private int breakTicks;
    private BlockPos renderPos;

    public ModuleAutoCrystalRewrite() {
        INSTANCE = this;
    }

    @Override
    public void onSetting() {
        this.status(settingGrim.getValue() ? "Grim" : "Normal");
    }

    public void onUpdate() {
        if (NullUtil.isPlayerWorld() || mc.player == null || mc.level == null) return;
        if (placeTicks > 0) placeTicks--;
        if (breakTicks > 0) breakTicks--;

        Player target = findTarget();
        if (target == null) {
            renderPos = null;
            return;
        }

        if (settingBreak.getValue()) doBreak(target);
        if (settingPlace.getValue()) doPlace(target);
    }

    private Player findTarget() {
        return mc.level.players().stream()
                .filter(p -> p != mc.player)
                .filter(p -> !p.isRemoved())
                .filter(p -> p.isAlive())
                .filter(p -> mc.player.distanceTo(p) <= settingTargetRange.getValue().floatValue())
                .filter(p -> !isFriend(p.getName().getString()))
                .min(Comparator.comparingDouble(p -> mc.player.distanceToSqr(p)))
                .orElse(null);
    }

    private boolean isFriend(String name) {
        try {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    private void doBreak(Player target) {
        if (breakTicks > 0) return;
        List<Entity> crystals = mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(settingRange.getValue().doubleValue()),
                e -> e.getType() == EntityType.END_CRYSTAL && e.isAlive());
        Entity best = null;
        double bestDamage = 0;
        for (Entity e : crystals) {
            if (e.getType() != EntityType.END_CRYSTAL) continue;
            double d = mc.player.distanceTo(e);
            if (d > settingRange.getValue().doubleValue()) continue;
            double dmg = estimateDamage(e.position(), target);
            double self = estimateDamage(e.position(), mc.player);
            if (dmg < 2.0 && target.distanceTo(e) > 4.0) continue;
            if (self > settingMaxSelf.getValue().doubleValue()) continue;
            if (self > mc.player.getHealth() + mc.player.getAbsorptionAmount() - 1.0) continue;
            if (dmg >= bestDamage) {
                bestDamage = dmg;
                best = e;
            }
        }
        if (best != null) {
            mc.gameMode.attack(mc.player, best);
            mc.player.swing(InteractionHand.MAIN_HAND);
            breakTicks = settingBreakDelay.getValue().intValue();
        }
    }

    private void doPlace(Player target) {
        if (placeTicks > 0) return;
        int crystalSlot = findCrystalSlot();
        if (crystalSlot == -1) return;

        BlockPos bestPos = null;
        double bestDamage = -1;

        BlockPos base = target.blockPosition();
        int r = (int) Math.ceil(settingPlaceRange.getValue().doubleValue());
        for (int x = -r; x <= r; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = base.offset(x, y, z);
                    if (!canPlace(pos)) continue;
                    Vec3 crystalPos = crystalVec(pos);
                    double dist = mc.player.getEyePosition().distanceTo(crystalPos);
                    if (dist > settingPlaceRange.getValue().doubleValue()) continue;
                    double targetDmg = estimateDamage(crystalPos, target);
                    double selfDmg = estimateDamage(crystalPos, mc.player);
                    double minDmg = settingMinDamage.getValue().doubleValue();
                    if (settingFacePlace.getValue() && target.getHealth() + target.getAbsorptionAmount() <= settingFaceHP.getValue().doubleValue()) minDmg = 2.0;
                    if (targetDmg < minDmg) continue;
                    if (selfDmg > settingMaxSelf.getValue().doubleValue()) continue;
                    if (selfDmg > mc.player.getHealth() + mc.player.getAbsorptionAmount() - 1.0) continue;
                    if (targetDmg > bestDamage) {
                        bestDamage = targetDmg;
                        bestPos = pos;
                    }
                }
            }
        }

        if (bestPos == null) {
            renderPos = null;
            return;
        }

        renderPos = bestPos;
        int old = SlotUtil.getCurrentItemSlotHotBar();
        boolean switched = false;
        if (mc.player.getMainHandItem().getItem() != Items.END_CRYSTAL) {
            if (!settingAutoSwitch.getValue()) return;
            if (crystalSlot < 0 || crystalSlot > 8) return;
            SlotUtil.setCurrentItem(crystalSlot);
            switched = true;
        }

        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(bestPos).add(0, 0.5, 0), Direction.UP, bestPos, false);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        mc.player.swing(InteractionHand.MAIN_HAND);

        if (switched && settingSilent.getValue()) {
            SlotUtil.setCurrentItem(old);
        }

        placeTicks = settingPlaceDelay.getValue().intValue() + (settingGrim.getValue() ? 1 : 0);
    }

    private boolean canPlace(BlockPos pos) {
        if (mc.level == null) return false;
        if (!(mc.level.getBlockState(pos).is(Blocks.OBSIDIAN) || mc.level.getBlockState(pos).is(Blocks.BEDROCK))) return false;
        BlockPos up1 = pos.above();
        BlockPos up2 = pos.above(2);
        if (!mc.level.getBlockState(up1).isAir()) return false;
        if (!mc.level.getBlockState(up2).isAir()) return false;
        AABB box = new AABB(up1.getX(), up1.getY(), up1.getZ(), up1.getX() + 1.0, up1.getY() + 2.0, up1.getZ() + 1.0);
        List<Entity> blocking = mc.level.getEntities((Entity) null, box, e -> e.getType() != EntityType.END_CRYSTAL && e.isAlive());
        return blocking.isEmpty();
    }

    private Vec3 crystalVec(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
    }

    private double estimateDamage(Vec3 explosion, Player target) {
        double distance = target.position().add(0, target.getBbHeight() * 0.5, 0).distanceTo(explosion);
        double exposure = 1.0 - (distance / 12.0);
        if (exposure <= 0) return 0;
        double impact = (exposure * exposure + exposure) / 2.0 * 7.0 * 12.0 + 1.0;
        return impact;
    }

    private int findCrystalSlot() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getItem(i).getItem() == Items.END_CRYSTAL) return i;
        }
        return -1;
    }

    public void onRender3D() {
    }
}

