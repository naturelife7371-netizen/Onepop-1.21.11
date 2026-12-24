package rina.onepop.club.client.module.combat;

import net.minecraft.ChatFormatting;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.EntityMinecart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.render.RenderUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.awt.*;

/**
 * @author SrRina
 * @since 22/05/2021 at 02:54
 **/
@Registry(name = "Auto-Minecart Bomb", tag = "AutoMinecartBomb", description = "Bombs enemy using Minecart with TNT!", category = ModuleCategory.COMBAT)
public class ModuleAutoMinecartBomb extends Module {
    // Misc.
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "Ignore naked players.", true);
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render swing!", true);
    public static ValueBoolean settingRetrace = new ValueBoolean("Retrace", "Retrace", "Retrace confirm for packets!", true);
    public static ValueNumber settingPlaceRange = new ValueNumber("Place Range", "PlaceRange", "Sets place range.", 4f, 1f, 6f);
    public static ValueNumber settingAmountTNTsPackets = new ValueNumber("Packets", "Packets", "Amount TNTs packets by trail.", 64, 1, 64);
    public static ValueEnum settingRotates = new ValueEnum("Rotates", "Rotates", "Rotates modes!", Rotation.SEND);

    private boolean railOnFloor;

    private int railSlot;
    private int minecartWithTNTSlot;

    private Player targetPlayer;

    @Override
    public void onRender3D() {
        if (NullUtil.isPlayerWorld() || this.minecartWithTNTSlot == -1 || this.railSlot == -1 || this.targetPlayer == null || mc.player.distanceTo(this.targetPlayer) > settingPlaceRange.getValue().floatValue()) {
            return;
        }

        final BlockPos targetPosition = EntityUtil.getFlooredEntityPosition(this.targetPlayer);

        if (this.railOnFloor) {
            RenderUtil.drawSolidBlock(camera, targetPosition.x, targetPosition.y, targetPosition.z, 1, 0, 1, new Color(0, 255, 0, 100));
        }

        boolean render = false;

        for (Entity entities : mc.level.entitiesForRendering()) {
            if (entities instanceof EntityMinecart && PositionUtil.collideBlockPos(EntityUtil.getFlooredEntityPosition(entities), targetPosition)) {
                render = true;

                break;
            }
        }

        if (render) {
            RenderUtil.drawSolidBlock(camera, targetPosition.x, targetPosition.y + 0.2f, targetPosition.z, 1f, 0.6f, 1f, new Color(255, 0, 0, 100));
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        this.minecartWithTNTSlot = SlotUtil.findItemSlotFromHotBar(Items.TNT_MINECART);
        this.railSlot = this.getFirstRail();

        this.targetPlayer = EntityUtil.getTarget(13f, false, settingAntiNaked.getValue());

        if (this.targetPlayer == null || this.minecartWithTNTSlot == -1 || this.railSlot == -1) {
            if (this.minecartWithTNTSlot == -1 || this.railSlot == -1) {
                this.print(ChatFormatting.YELLOW + "Sorry, there is no Minecarts/rail on your hot bar.");
                this.setDisabled();
            }

            return;
        }

        final BlockPos targetPosition = EntityUtil.getFlooredEntityPosition(this.targetPlayer);
        final Block targetBlock = BlockUtil.getBlock(targetPosition);

        this.railOnFloor = this.checkRail(targetBlock);

        if (this.railOnFloor) {
            for (int packets = 0; packets < settingAmountTNTsPackets.getValue().intValue(); packets++) {
                this.doPlace(targetPosition, this.minecartWithTNTSlot, null);
            }
        } else {
            this.doPlace(targetPosition, this.railSlot, Blocks.RAIL);
        }
    }

    public void doPlace(BlockPos place, int slot, Block type) {
        if (slot == -1 || (float)Math.sqrt(mc.player.distanceToSqr(place.x, place.y, place.z)) > settingPlaceRange.getValue().floatValue()) {
            return;
        }

        final Direction facing = Direction.UP;
        final BlockPos offset = type == null ? place : place.offset(facing.getOpposite());

        if (!BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(offset)) && !BlockUtil.isAir(offset)) {
            final Vec3 hit = PositionUtil.calculateHitPlace(offset, facing);
            final float[] rotates = RotationUtil.getPlaceRotation(hit);

            RotationManager.task(settingRotates.getValue(), rotates);

            SlotUtil.setServerCurrentItem(slot);

            mc.player.connection.send(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, new BlockHitResult(new Vec3(offset.getX() + 0f, offset.getY() + 0f, offset.getZ() + 0f), facing, offset, false), 0));

            if (settingRetrace.getValue() && type != null) {
                mc.level.setBlock(place, type.defaultBlockState(), 3);
            }

            if (settingRenderSwing.getValue()) {
                mc.player.swing(InteractionHand.MAIN_HAND);
            } else {
                mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
            }

            SlotUtil.setServerCurrentItem(mc.player.inventory.currentItem);
        }
    }

    public int getFirstRail() {
        int slot = -1;

        for (int i = 0; i < 9; i++) {
            final Item item = SlotUtil.getItem(i);

            if (this.checkRail(item)) {
                slot = i;

                break;
            }
        }

        return slot;
    }

    public boolean checkRail(Block block) {
        return block == Blocks.RAIL || block == Blocks.ACTIVATOR_RAIL || block == Blocks.DETECTOR_RAIL || block == Blocks.POWERED_RAIL;
    }
}
