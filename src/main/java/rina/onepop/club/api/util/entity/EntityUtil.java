package rina.onepop.club.api.util.entity;

import me.rina.turok.util.TurokMath;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.social.Social;
import rina.onepop.club.api.social.management.SocialManager;
import rina.onepop.club.api.social.type.SocialType;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.api.util.world.BlocksUtil;
import rina.onepop.club.client.module.client.ModuleGeneral;

import java.awt.*;

/**
 * @author SrRina
 * @since 15/02/2021 at 18:11
 **/
public class EntityUtil {
    public static BlockPos getEntityFlooredPosition(Entity entity, double offset) {
        return BlockPos.containing(entity.getX() + offset, entity.getY() + offset, entity.getZ() + offset);
    }

    public static boolean isEntityBurrowed(final Entity entity) {
        final BlockPos position = getEntityFlooredPosition(entity, 0.5d);
        final Block block = BlockUtil.getBlock(position);

        return BlockUtil.getHardness(position) != -1 && (block == Blocks.OBSIDIAN || block == Blocks.ENDER_CHEST || block instanceof SkullBlock);
    }

    public static BlockPos getFlooredEntityPosition(final Entity entity) {
        return BlockPos.containing(Math.floor(entity.getX()), entity.getY(), Math.floor(entity.getZ()));
    }

    public static boolean heldSword(final Player player) {
        return player != null && (rina.onepop.club.api.util.item.ItemUtil.isSword(player.getOffhandItem().getItem()) || rina.onepop.club.api.util.item.ItemUtil.isSword(player.getMainHandItem().getItem()));
    }

    public static double getDistance(final Entity entity) {
        return getDistance(entity, Onepop.MC.player);
    }

    public static double getDistance(final Entity entityOne, final Entity entityTwo) {
        if (entityOne == null || entityTwo == null) {
            return 0.0D;
        }

        final BlockPos flooredEntityOnePosition = BlockPos.containing(Math.floor(entityOne.getX()), Math.floor(entityOne.getY()), Math.floor(entityOne.getZ()));
        final BlockPos flooredEntityTwoPosition = BlockPos.containing(Math.floor(entityTwo.getX()), Math.floor(entityTwo.getY()), Math.floor(entityTwo.getZ()));

        if (flooredEntityTwoPosition.getY() == flooredEntityOnePosition.getY()) {
            final Vec3 realVecPosition = new Vec3(entityOne.getX(), flooredEntityTwoPosition.getY(), entityOne.getZ());
            return entityTwo.distanceToSqr(realVecPosition.x, realVecPosition.y, realVecPosition.z);
        }

        if (flooredEntityTwoPosition.getY() != flooredEntityOnePosition.getY() && flooredEntityTwoPosition.above().getY() == flooredEntityOnePosition.getY()) {
            final Vec3 realVecPosition = new Vec3(entityOne.getX(), flooredEntityTwoPosition.getY(), entityOne.getZ());
            return entityTwo.distanceToSqr(realVecPosition.x, realVecPosition.y, realVecPosition.z);
        }

        return entityTwo.distanceTo(entityOne);
    }

    public static double getDistance(final Vec3 one, final Vec3 two) {
        final BlockPos flooredEntityOnePosition = BlockPos.containing(Math.floor(one.x), Math.floor(one.y), Math.floor(one.z));
        final BlockPos flooredEntityTwoPosition = BlockPos.containing(Math.floor(two.x), Math.floor(two.y), Math.floor(two.z));

        if (flooredEntityTwoPosition.getY() == flooredEntityOnePosition.getY()) {
            final Vec3 realVecPosition = new Vec3(one.x, flooredEntityTwoPosition.getY(), one.z);
            return TurokMath.getDistance(two, realVecPosition.x, realVecPosition.y, realVecPosition.z);
        }

        if (flooredEntityTwoPosition.getY() != flooredEntityOnePosition.getY() && flooredEntityTwoPosition.above().getY() == flooredEntityOnePosition.getY()) {
            final Vec3 realVecPosition = new Vec3(one.x, flooredEntityTwoPosition.getY(), one.z);
            return TurokMath.getDistance(two, realVecPosition.x, realVecPosition.y, realVecPosition.z);
        }

        return TurokMath.getDistance(two, one);
    }

    public static boolean isPlayerSurrounded(Player entityPlayer) {
        for (BlockPos add : BlocksUtil.FULL_SURROUND) {
            final BlockPos offset = BlockPos.containing(Math.floor(entityPlayer.getX()), Math.floor(entityPlayer.getY()), Math.floor(entityPlayer.getZ())).offset(add);

            if (BlockUtil.isAir(offset)) {
                return false;
            }
        }

        return true;
    }

    public static boolean isPlayerNaked(Player entityPlayer) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                ItemStack stack = entityPlayer.getItemBySlot(slot);
                if (stack != null && !stack.isEmpty() && stack.getItem() != Items.AIR) {
                    return false;
                }
            }
        }
        return true;
    }

    public static Vec3 eye(Entity entity) {
        return new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
    }

    public static Player getTarget(float range, boolean unsafe, boolean naked) {
        final Minecraft mc = Onepop.getMinecraft();
        if (mc.level == null || mc.player == null) {
            return null;
        }

        /* The target. */
        Player target = null;
        float distance = range;

        for (Player entities : mc.level.players()) {
            if (entities.isRemoved() || !entities.isAlive() || entities == mc.player || (SocialManager.get(entities.getName().getString()) != null && SocialManager.get(entities.getName().getString()).getType() == SocialType.FRIEND)) {
                continue;
            }

            if (mc.player.distanceTo(entities) > range) {
                continue;
            }

            if (SocialManager.get(entities.getName().getString()) != null && SocialManager.get(entities.getName().getString()).getType() == SocialType.ENEMY) {
                return entities;
            }

            if (naked && isPlayerNaked(entities)) {
                continue;
            }

            boolean flag = isPlayerSurrounded(entities);
            float diff = mc.player.distanceTo(entities);

            if (unsafe) {
                if (!flag) {
                    return entities;
                }
            }

            if (diff < distance) {
                target = entities;
                distance = diff;
            }
        }

        return target;
    }

    public static Color getColor(Player player, Color color) {
        Social user = SocialManager.get(player.getName().getString());

        if (user != null && user.getType() == SocialType.FRIEND) {
            return ModuleGeneral.settingFriendColor.getColor(255);
        }

        return color;
    }

    public static Vec3 getInterpolatedLinearVec(Entity entity, float ticks) {
        return new Vec3(
                TurokMath.lerp(entity.xo, entity.getX(), ticks),
                TurokMath.lerp(entity.yo, entity.getY(), ticks),
                TurokMath.lerp(entity.zo, entity.getZ(), ticks)
        );
    }
}
