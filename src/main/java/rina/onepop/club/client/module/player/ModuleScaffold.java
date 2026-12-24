package rina.onepop.club.client.module.player;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.PlayerUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 31/05/2021 at 01:23
 *
 * Good night kisses!
 **/
@Registry(name = "Scaffold", tag = "Scaffold", description = "Automatically places a block in your feet.", category = ModuleCategory.PLAYER)
public class ModuleScaffold extends Module {
    /* Misc. */
    public static ValueBoolean settingNoForceRotate = new ValueBoolean("No Force Rotate", "NoForceRotate", "Prevents server rotation.", false);
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render swing place.", false);
    public static ValueBoolean settingBoost = new ValueBoolean("Boost", "Boost", "Boost you for places block.", true);
    public static ValueBoolean settingBoostAir = new ValueBoolean("Boost Air", "BoostAir", "Ignore on ground for boost.", false);
    public static ValueNumber settingBoostY = new ValueNumber("Boost Y", "BoostY", "The boost value.", 300, 0, 420);
    public static ValueEnum settingRotate = new ValueEnum("Rotate", "Rotate", "Modes for rotate.", Rotation.SEND);

    private boolean withOffhand;
    private int blockSlot;

    private final Direction[] incompleteFaces = {
            Direction.DOWN,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.WEST,
            Direction.EAST
    };

    @Override
    public void onSetting() {
        settingBoostAir.setEnabled(settingBoost.getValue());
        settingBoostY.setEnabled(settingBoost.getValue());
    }

    @Listener
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket && settingNoForceRotate.getValue()) {
            final ClientboundPlayerPositionPacket packet = (ClientboundPlayerPositionPacket) event.getPacket();

            packet.yaw = mc.player.getYaw();
            packet.pitch = mc.player.getPitch();
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        this.withOffhand = mc.player.getOffhandItem().getItem() instanceof BlockItem;
        this.blockSlot = this.findFirstBlock();

        final BlockPos downBlock = PlayerUtil.getBlockPos().down();
        final BlockPos horizontalBlock = downBlock.offset(mc.player.getHorizontalFacing());

        if ((!this.withOffhand && this.blockSlot == -1) || mc.options.keyShift.isDown()) {
            return;
        }

        if (mc.options.keyJump.isDown()) {
            if (this.checkPlace(downBlock, Direction.WEST)) {
                this.doPlace(downBlock, Direction.WEST);
            } else if (this.checkPlace(downBlock, Direction.EAST)) {
                this.doPlace(downBlock, Direction.EAST);
            } else if (this.checkPlace(downBlock, Direction.SOUTH)) {
                this.doPlace(downBlock, Direction.SOUTH);
            } else if (this.checkPlace(downBlock, Direction.NORTH)) {
                this.doPlace(downBlock, Direction.NORTH);
            } else if (this.checkPlace(downBlock, Direction.DOWN)) {
                this.doPlace(downBlock, Direction.DOWN);
            } else if (this.checkPlace(downBlock, Direction.UP)) {
                this.doPlace(downBlock, Direction.UP);
            }
        } else {
            if (this.checkPlace(downBlock, Direction.WEST)) {
                this.doPlace(downBlock, Direction.WEST);
            } else if (this.checkPlace(downBlock, Direction.EAST)) {
                this.doPlace(downBlock, Direction.EAST);
            } else if (this.checkPlace(downBlock, Direction.SOUTH)) {
                this.doPlace(downBlock, Direction.SOUTH);
            } else if (this.checkPlace(downBlock, Direction.NORTH)) {
                this.doPlace(downBlock, Direction.NORTH);
            } else if (this.checkPlace(downBlock, Direction.DOWN)) {
                this.doPlace(downBlock, Direction.DOWN);
            } else if (this.checkPlace(downBlock, Direction.UP)) {
                this.doPlace(downBlock, Direction.UP);
            }

            if (this.checkPlace(horizontalBlock, Direction.WEST)) {
                this.doPlace(horizontalBlock, Direction.WEST);
            } else if (this.checkPlace(horizontalBlock, Direction.EAST)) {
                this.doPlace(horizontalBlock, Direction.EAST);
            } else if (this.checkPlace(horizontalBlock, Direction.SOUTH)) {
                this.doPlace(horizontalBlock, Direction.SOUTH);
            } else if (this.checkPlace(horizontalBlock, Direction.NORTH)) {
                this.doPlace(horizontalBlock, Direction.NORTH);
            } else if (this.checkPlace(horizontalBlock, Direction.DOWN)) {
                this.doPlace(horizontalBlock, Direction.DOWN);
            } else if (this.checkPlace(horizontalBlock, Direction.UP)) {
                this.doPlace(horizontalBlock, Direction.UP);
            }
        }
    }

    public int findFirstBlock() {
        for (int i = 0; i < 9; i++) {
            final Item items = mc.player.getInventory().getItem(i).getItem();

            if (items instanceof BlockItem) {
                return i;
            }
        }

        return -1;
    }

    public boolean checkPlace(BlockPos place, Direction facing) {
        final BlockPos offset = place.offset(facing);

        return BlockUtil.isAir(place) && !BlockUtil.isAir(offset);
    }

    public void doPlace(BlockPos place, Direction facing) {
        final BlockPos offset = place.offset(facing);
        Vec3 hit = PositionUtil.calculateHitPlace(offset, facing.getOpposite());

        // I removed the facing, maybe it makes the place slow...?
        float facingX = 0.5f;
        float facingY = 0.5f;
        float facingZ = 0.5f;

        boolean flagSneak = BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(offset));

        float[] rotates = RotationUtil.getPlaceRotation(hit);

        // Send task!
        if (settingRotate.getValue() != Rotation.NONE /* || (this.counter.getCount(place) == null && settingRotate.getValue() == RotationManager.Rotation.SEND) */) {
            RotationManager.task(settingRotate.getValue(), rotates);
        }

        Hand hand = this.withOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

        if (!this.withOffhand) {
            mc.player.connection.send(new ServerboundSetCarriedItemPacket(this.blockSlot));
        }

        if (flagSneak) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));
        }

        mc.player.connection.send(new ServerboundUseItemOnPacket(offset, facing.getOpposite(), hand, facingX, facingY, facingZ));
        mc.level.setBlockState(place, Block.getBlockFromItem(SlotUtil.getItem(this.blockSlot)).getBlockState().getBaseState());

        if (settingRenderSwing.getValue()) {
            mc.player.swingArm(hand);
        } else {
            mc.player.connection.send(new ServerboundSwingPacket(hand));
        }

        if (flagSneak) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
        }

        if (!this.withOffhand) {
            mc.player.connection.send(new ServerboundSetCarriedItemPacket(mc.player.getInventory().selected));
        }
    }
}
