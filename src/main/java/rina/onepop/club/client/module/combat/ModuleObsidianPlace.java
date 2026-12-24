package rina.onepop.club.client.module.combat;

/**
 * @author Rina
 * @since 02/10/2021 at 10:56am
 **/

import me.rina.turok.util.TurokTick;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.api.util.world.BlocksUtil;
import rina.onepop.club.api.util.world.CrystalUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import rina.onepop.club.client.module.combat.autocrystalrewrite.ModuleAutoCrystalRewrite;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 02/10/2021 at 11:34am
 **/
@Registry(name = "Obsidian Place", tag = "ObsidianPlace", description = "Place obsidian for Auto-Crystal.", category = ModuleCategory.COMBAT)
public class ModuleObsidianPlace extends Module {
    // Misc.
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render place swing.", true);
    public static ValueBoolean settingAirPlace = new ValueBoolean("Air Place", "AirPlace", "Option for air place.", false);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Delay for place.", 2f, 0f, 10f);
    public static ValueNumber settingPlaceRange = new ValueNumber("Place Range", "PlaceRange", "Sets place range.", 2f, 2f, 6f);
    public static ValueNumber settingSelfDamage = new ValueNumber("Self Damage", "SelfDamage", "Sets self damage.", 8, 0, 36);
    public static ValueEnum settingRotate = new ValueEnum("Rotation", "Rotation", "Rotation.", Rotation.REL);

    private final TurokTick delay = new TurokTick();

    private boolean withOffhand;
    private int obsidianSlot;

    @Listener
    public void onRunTickEvent(RunTickEvent event) {
        if (!ModuleAutoCrystalRewrite.INSTANCE.isEnabled()) {
            return;
        }

        final Player entity = ModuleAutoCrystalRewrite.INSTANCE.getEntity();

        if (entity == null) {
            return;
        }

        this.obsidianSlot = SlotUtil.findItemSlotFromHotBar(Blocks.OBSIDIAN.asItem());
        this.withOffhand = mc.player.getOffhandItem().getItem() == Blocks.OBSIDIAN.asItem();

        if (this.obsidianSlot == -1 && !this.withOffhand) {
            return;
        }

        if (delay.isPassedMS(settingDelay.getValue().floatValue() * 10f)) {
            BlockPos position = this.findObsidianPlace(entity);

            if (position != null) {
                this.doPlace(position);

                delay.reset();
            }
        }
    }

    public boolean doPlace(BlockPos place) {
        boolean state = false;

        for (Direction faces : Direction.values()) {
            final BlockPos offset = place.offset(faces);
            final Block block = mc.level.getBlockState(offset).getBlock();

            if (block != Blocks.AIR || settingAirPlace.getValue()) {
                final Direction facing = faces.getOpposite();
                final Vec3 hit = PositionUtil.calculateHitPlace(offset, facing);

                // I removed the facing, maybe it makes the place slow...?
                float facingX = 0.5f;
                float facingY = 0.5f;
                float facingZ = 0.5f;

                boolean flagSneak = BlockUtil.BLACK_LIST.contains(block);

                if (!this.withOffhand) {
                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(this.obsidianSlot));
                }

                float[] rotates = RotationUtil.getPlaceRotation(hit);

                // Send task!
                RotationManager.task(settingRotate.getValue(), rotates);

                InteractionHand hand = this.withOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SNEAKING));
                }

                mc.player.connection.send(new ServerboundUseItemOnPacket(hand, new BlockHitResult(new Vec3(offset.getX() + facingX, offset.getY() + facingY, offset.getZ() + facingZ), facing, offset, false), 0));

                if (settingRenderSwing.getValue()) {
                    mc.player.swing(hand);
                } else {
                    mc.player.connection.send(new ServerboundSwingPacket(hand));
                }

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SNEAKING));
                }

                if (!this.withOffhand) {
                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(mc.player.inventory.currentItem));
                }

                state = true;

                break;
            }
        }

        return state;
    }

    public BlockPos findObsidianPlace(Player target) {
        BlockPos position = null;
        float damage = 0.5f;

        for (BlockPos places : BlocksUtil.getSphereList(settingPlaceRange.getValue().floatValue())) {
            if (BlockUtil.getBlock(places) == Blocks.OBSIDIAN && BlockUtil.isAir(places.above()) && (settingAirPlace.getValue() || BlockUtil.isAir(places.above()))) {
                float targetDamage = CrystalUtil.calculateDamage(places, target);

                if (targetDamage > damage) {
                    position = null;

                    break;
                }
            }

            if (BlockUtil.isPlaceableExcludingBlackListCustomMask(places, BlockUtil.MASK_FACING_NON_UP) && BlockUtil.isAir(places.offset(0, 1, 0)) && (settingAirPlace.getValue() || BlockUtil.isAir(places.offset(0, 2, 0)))) {
                float selfDamage = CrystalUtil.calculateDamage(places.below(), mc.player);
                float targetDamage = CrystalUtil.calculateDamage(places.below(), target);

                if (targetDamage > damage && selfDamage < settingSelfDamage.getValue().floatValue()) {
                    damage = targetDamage;
                    position = places;
                }
            }
        }

        return position;
    }

    public boolean isPlaceable(BlockPos position) {
        return !BlockUtil.isAir(position.offset(0, -1, 0)) ||
               !BlockUtil.isAir(position.offset(1, 0, 0))  ||
               !BlockUtil.isAir(position.offset(-1, 0, 0)) ||
               !BlockUtil.isAir(position.offset(0, 0, 1))  ||
               !BlockUtil.isAir(position.offset(0, 0, -1));
    }

    public boolean isCrystalPlaceable(BlockPos position, boolean newMinecraftVersion) {
        final BlockPos boostY = position.offset(0, 1, 0);
        final BlockPos boostYY = position.offset(0, 2, 0);
        final BlockPos boostYYY = position.offset(0, 3, 0);

        try {
            if (mc.level.getBlockState(position).getBlock() != Blocks.BEDROCK && mc.level.getBlockState(position).getBlock() != Blocks.OBSIDIAN) {
                return false;
            }

            if ((mc.level.getBlockState(boostY).getBlock() != Blocks.AIR || (mc.level.getBlockState(boostYY).getBlock() != Blocks.AIR && !newMinecraftVersion))) {
                return false;
            }

            for (final Object entity : mc.level.getEntitiesWithinAABB(Entity.class, new AABB(boostY))) {
                if (!(entity instanceof EndCrystal)) {
                    return false;
                }
            }

            for (final Object entity : mc.level.getEntitiesWithinAABB(Entity.class, new AABB(boostYY))) {
                if (!(entity instanceof EndCrystal)) {
                    return false;
                }
            }

            for (final Object entity : mc.level.getEntitiesWithinAABB(Entity.class, new AABB(boostYYY))) {
                if (entity instanceof EndCrystal) {
                    return false;
                }
            }
        } catch (Exception ignored) {
            return false;
        }

        return true;
    }
}
