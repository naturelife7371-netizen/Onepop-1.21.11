package rina.onepop.club.api.util.world;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Explosion;
import rina.onepop.club.api.util.math.PositionUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ??
 * @since ??
 **/
public class CrystalUtil {
    final static Minecraft mc = Minecraft.getInstance();

    /**
     * Verify self damage.
     *
     * @param position - The position requested.
     * @param suicide - Preserve suicide.
     * @return - True if we get a lot self damage, else False.
     */
    public static boolean isSelfDamage(Player target, BlockPos position, boolean suicide, int damage) {
        if (suicide || mc.player == null) {
            return false;
        }

        float k = calculateDamage(position.getX(), position.getY(), position.getZ(), target);
        float self = calculateDamage(position.getX(), position.getY(), position.getZ(), mc.player);

        return ((self > k && !(k < target.getHealth())) || self - 0.5 > damage);
    }

    public static boolean isFacePlace(BlockPos pos, Player target) {
        boolean moment = false;

        BlockPos targetPos = BlockPos.containing(Math.floor(target.getX()), Math.floor(target.getY()), Math.floor(target.getZ()));

        for (BlockPos add : BlockUtil.FULL_BLOCK_ADD) {
            BlockPos added = pos.offset(add);

            if (PositionUtil.collideBlockPos(added, targetPos.below()) || PositionUtil.collideBlockPos(added, targetPos.above())) {
                continue;
            }

            if (PositionUtil.collideBlockPos(added, targetPos)) {
                moment = true;

                break;
            }
        }

        return moment;
    }

    public static List<BlockPos> getSphereCrystalPlace(final float range, final boolean thirteen, final boolean specialEntityCheck) {
        final List<BlockPos> list = new ArrayList<>();
        if (mc.player == null) {
            return list;
        }

        final BlockPos selfPos = BlockPos.containing(mc.player.getX(), mc.player.getY(), mc.player.getZ());

        for (int x = (int) (selfPos.getX() - range); x <= selfPos.getX() + range; x++) {
            for (int z = (int) (selfPos.getZ() - range); z <= selfPos.getZ() + range; z++) {
                for (int y = (int) (selfPos.getY() - range); y <= selfPos.getY() + range; y++) {
                    double dist = (selfPos.getX() - x) * (selfPos.getX() - x) + (selfPos.getZ() - z) * (selfPos.getZ() - z) + (selfPos.getY() - y) * (selfPos.getY() - y);

                    if (dist < range * range) {
                        BlockPos block = new BlockPos(x, y, z);

                        if (isCrystalPlaceable(block, thirteen, specialEntityCheck)) {
                            list.add(block);
                        }
                    }
                }
            }
        }

        return list;
    }

    public static boolean isCrystalPlaceable(final BlockPos blockPos, final boolean thirteen, final boolean specialEntityCheck) {
        if (mc.level == null) {
            return false;
        }

        final BlockPos boostY = blockPos.above();
        final BlockPos boostYY = blockPos.above(2);
        final BlockPos boostYYY = blockPos.above(3);

        try {
            Block base = mc.level.getBlockState(blockPos).getBlock();
            if (base != Blocks.BEDROCK && base != Blocks.OBSIDIAN) {
                return false;
            }

            if ((!mc.level.getBlockState(boostY).isAir() || (!mc.level.getBlockState(boostYY).isAir() && !thirteen))) {
                return false;
            }

            if (!specialEntityCheck) {
                return mc.level.getEntitiesOfClass(Entity.class, new AABB(boostY)).isEmpty() && mc.level.getEntitiesOfClass(Entity.class, new AABB(boostYY)).isEmpty();
            }

            for (final Entity entity : mc.level.getEntitiesOfClass(Entity.class, new AABB(boostY))) {
                if (!(entity instanceof EndCrystal)) {
                    return false;
                }
            }

            for (final Entity entity : mc.level.getEntitiesOfClass(Entity.class, new AABB(boostYY))) {
                if (!(entity instanceof EndCrystal)) {
                    return false;
                }
            }

            for (final Entity entity : mc.level.getEntitiesOfClass(Entity.class, new AABB(boostYYY))) {
                if (entity instanceof EndCrystal) {
                    return false;
                }
            }
        } catch (Exception ignored) {
            return false;
        }

        return true;
    }

    public static boolean isCrystalPlaceable(final BlockPos pos) {
        if (mc.level == null) {
            return false;
        }

        final Block block = mc.level.getBlockState(pos).getBlock();

        if (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK) {
            final Block floor = mc.level.getBlockState(pos.above()).getBlock();
            final Block ceil = mc.level.getBlockState(pos.above(2)).getBlock();

            if (floor == Blocks.AIR && ceil == Blocks.AIR) {
                return mc.level.getEntities(null, new AABB(pos.above())).isEmpty() && mc.level.getEntities(null, new AABB(pos.above(2))).isEmpty();
            }
        }

        return false;
    }

    private float calculate(final BlockPos pos, final Player player) {
        return calculate(pos.getX() + 0.5F, pos.getY() + 1, pos.getZ() + 0.5F, player);
    }

    public static float calculate(final double x, final double y, final double z, final LivingEntity base) {
        if (mc.level == null || base == null) {
            return 0.0F;
        }

        double distance = Math.sqrt(base.distanceToSqr(x, y, z)) / 12.0D;
        if (distance > 1.0D) {
            return 0.0F;
        }

        double densityDistance = (1.0D - distance) * getSeenPercent(new Vec3(x, y, z), base);
        float damage = getDifficultyMultiplier((float) ((densityDistance * densityDistance + densityDistance) / 2.0D * 7.0D * 12.0D + 1.0D));

        DamageSource damageSource = mc.level.damageSources().explosion(null);
        try {
            float armor = (float) base.getArmorValue();
            float toughness = (float) base.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            damage = CombatRules.getDamageAfterAbsorb(base, damage, damageSource, armor, toughness);
        } catch (Throwable ignored) {
        }

        MobEffectInstance resistance = base.getEffect(MobEffects.RESISTANCE);
        if (resistance != null) {
            int amp = resistance.getAmplifier() + 1;
            damage = damage * (25 - (amp * 5)) / 25.0F;
        }

        return Math.max(damage, 0.0F);
    }

    public static float getDifficultyMultiplier(float distance) {
        if (mc.level == null) {
            return distance;
        }

        switch (mc.level.getDifficulty()) {
            case PEACEFUL:
                return 0.0F;
            case EASY:
                return Math.min(distance / 2.0F + 1.0F, distance);
            case HARD:
                return distance * 3.0F / 2.0F;
            default:
                return distance;
        }
    }

    public static float calculateDamage(BlockPos pos, Entity entity) {
        return calculateDamage(pos.getX() + 0.5f, pos.getY() + 1, pos.getZ() + 0.5, entity);
    }

    public static float calculateDamage(double posX, double posY, double posZ, Entity entity) {
        if (entity == null) {
            return 0.0f;
        }

        final float doubleExplosionSize = 12.0f;
        final double distancedsize = entity.distanceToSqr(posX, posY, posZ) / (doubleExplosionSize * doubleExplosionSize);
        final Vec3 vec3d = new Vec3(posX, posY, posZ);
        double blockDensity = getSeenPercent(vec3d, entity);

        final double v = (1.0 - distancedsize) * blockDensity;
        final float damage = (float) ((v * v + v) / 2.0 * 7.0 * doubleExplosionSize + 1.0);

        double finald = 1.0;

        if (entity instanceof LivingEntity living) {
            finald = getBlastReduction(living, getDamageMultiplied(damage));
        } else {
            finald = damage;
        }

        return (float) finald;
    }

    public static float getBlastReduction(final LivingEntity entity, final float damageI) {
        float damage = damageI;
        if (entity == null) {
            return 0.0f;
        }

        DamageSource source = entity.level().damageSources().explosion(null);
        try {
            damage = CombatRules.getDamageAfterAbsorb(entity, damage, source, (float) entity.getArmorValue(), (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        } catch (Throwable ignored) {
        }

        if (entity.hasEffect(MobEffects.RESISTANCE)) {
            MobEffectInstance resistance = entity.getEffect(MobEffects.RESISTANCE);
            if (resistance != null) {
                int amplifier = resistance.getAmplifier() + 1;
                damage -= damage * (amplifier * 0.2f);
            }
        }

        damage = Math.max(damage, 0.0f);
        return damage;
    }

    public static float getDamageMultiplied(final float damage) {
        if (mc.level == null) {
            return damage;
        }
        final int diff = mc.level.getDifficulty().getId();
        return damage * ((diff == 0) ? 0.0f : ((diff == 2) ? 1.0f : ((diff == 1) ? 0.5f : 1.5f)));
    }

    public static float calculateDamage(EndCrystal crystal, Entity entity) {
        return calculateDamage(crystal.getX(), crystal.getY(), crystal.getZ(), entity);
    }

    private static float getSeenPercent(Vec3 pos, Entity entity) {
        try {
            java.lang.reflect.Method m = Explosion.class.getDeclaredMethod("getSeenPercent", Vec3.class, Entity.class);
            m.setAccessible(true);
            Object r = m.invoke(null, pos, entity);
            if (r instanceof Float f) return f;
            if (r instanceof Double d) return d.floatValue();
        } catch (Throwable ignored) {
        }
        // Safe fallback for mapping differences.
        return 1.0f;
    }
}