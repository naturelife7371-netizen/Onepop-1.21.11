package rina.onepop.club.client.module.combat.holefiller;

import me.rina.turok.util.TurokTick;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.ISLClass;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.tool.CounterTool;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import rina.onepop.club.client.manager.world.BlockManager;
import rina.onepop.club.client.manager.world.HoleManager;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.util.ArrayList;
import java.util.List;

/**
 * @author SrRina
 * @since 06/03/2021 at 00:17
 **/
@Registry(name = "Hole Filler", tag = "HoleFiller", description = "Automatically places blocks in hole.", category = ModuleCategory.COMBAT)
public class ModuleHoleFiller extends Module {
    /* Misc. */
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "Preserve naked players.", true);
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render swing!", true);
    public static ValueBoolean settingOffhand = new ValueBoolean("Offhand", "Offhand", "Take block from offhand also!", true);
    public static ValueBoolean settingNoForceRotate = new ValueBoolean("No Force Rotate", "NoForceRotate", "Prevents server rotation.", false);
    public static ValueBoolean settingEntityVerify = new ValueBoolean("Entity Verify", "EntityVerify", "Verify for places.", false);
    public static ValueBoolean settingSmart = new ValueBoolean("Smart", "Smart", "Fill when is important.", false);
    public static ValueBoolean settingRetrace = new ValueBoolean("Retrace", "Retrace", "Make the place more fast.", false);
    public static ValueNumber settingRangeTrace = new ValueNumber("Range Trace", "RangeTrace", "Range trace for get target.", 6f, 0f, 13f);
    public static ValueNumber settingMinimumRange = new ValueNumber("Minimum Range", "MinimumRange", "Target minimum range for fill hole.", 2f, 0f, 4f);
    public static ValueNumber settingPlaceRange = new ValueNumber("Place Range", "PlaceRange", "Place range.", 4f, 1f, 5f);
    public static ValueNumber settingSafeRange = new ValueNumber("Safe Range", "SafeRange", "Prevent dies from self fill.", 2f, 0f, 4f);
    public static ValueNumber settingRotationsCooldown = new ValueNumber("Rotations Cooldown", "RotationsCooldown", "Cooldown for rotations.", 4, 0, 6);
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Modes for get block from inventory.", Mode.ALL);
    public static ValueEnum settingRotate = new ValueEnum("Rotate", "Rotate", "Rotates for you!", Rotation.SEND);

    private final CounterTool<BlockPos> counter = new CounterTool<>();
    private final TurokTick timeOut = new TurokTick();

    private boolean withOffhand;
    private int blockSlot;

    private Player targetPlayer;
    private final List<BlockPos> packetSentList = new ArrayList<>();

    @Override
    public void onSetting() {
        settingMinimumRange.setEnabled(settingSmart.getValue());
        settingSafeRange.setMinimum(0f);
    }

    @Override
    public void onDisable() {
        this.timeOut.reset();
    }

    @Override
    public void onEnable() {
        this.timeOut.reset();
        this.packetSentList.clear();
    }

    @Listener
    public void onListen(PacketEvent.Receive event) {
        if (event.getPacket() instanceof ClientboundPlayerPositionPacket && settingNoForceRotate.getValue()) {
            final ClientboundPlayerPositionPacket packet = (ClientboundPlayerPositionPacket) event.getPacket();

            packet.yaw = ISLClass.mc.player.getYaw();
            packet.pitch = ISLClass.mc.player.getPitch();
        }
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        // uuv
        final int uuv = this.findFirstBlock();

        this.blockSlot = uuv;
        this.withOffhand = uuv == 999 && settingOffhand.getValue();

        if (this.blockSlot == -1 && !this.withOffhand) {
            this.timeOut.reset();

            return;
        }

        if (this.timeOut.isPassedMS(3 * 1000) || !settingRetrace.getValue()) {
            this.packetSentList.clear();
            this.timeOut.reset();
        }

        this.targetPlayer = EntityUtil.getTarget(settingRangeTrace.getValue().floatValue(), false, settingAntiNaked.getValue());

        for (HoleManager.Hole holes : Onepop.getHoleManager().getHoleList()) {
            if (this.targetPlayer == null || this.packetSentList.contains(holes.getPosition())) {
                return;
            }

            final BlockPos position = holes.getPosition();
            final boolean flagSafe = (float)Math.sqrt(mc.player.distanceToSqr(position.x, position.y, position.z)) >= settingSafeRange.getValue().floatValue() || BlockManager.getAirSurroundPlayer().isEmpty();

            if ((!BlockUtil.isPlaceable(position) && ((this.withOffhand && mc.player.getOffhandItem().getItem() != Blocks.COBWEB.asItem() || SlotUtil.findItemSlotFromHotBar(Blocks.COBWEB.asItem()) != this.blockSlot)) && settingEntityVerify.getValue()) || (float)Math.sqrt(mc.player.distanceToSqr(position.x, position.y, position.z)) > settingPlaceRange.getValue().floatValue()) {
                continue;
            }

            if (this.counter.getCount(position) != null && this.counter.getCount(position) > settingRotationsCooldown.getValue().intValue()) {
                this.counter.remove(position);
            }

            if ((!settingSmart.getValue() || settingSmart.getValue() && EntityUtil.distanceTo(this.targetPlayer.getPositionVector(), PositionUtil.toVec(position)) <= settingMinimumRange.getValue().floatValue()) && flagSafe && this.doPlace(position)) {
                this.packetSentList.offset(holes.getPosition());

                continue;
            }
        }
    }

    public int findFirstBlock() {
        final Item itemOffhand = mc.player.getOffhandItem().getItem();

        if (this.isBlock(itemOffhand) && settingOffhand.getValue()) {
            return 999;
        }

        for (int i = 0; i < 9; i++) {
            final Item items = mc.player.inventory.getStackInSlot(i).getItem();

            if (this.isBlock(items)) {
                return i;
            }
        }

        return -1;
    }

    public boolean isBlock(final Item item) {
        final boolean flag = settingMode.getValue() == Mode.ALL;

        return (item == Blocks.COBWEB.asItem() && settingMode.getValue() == Mode.OBSIDIAN) || (item == Blocks.ENDER_CHEST.asItem() && settingMode.getValue() == Mode.ENCHEST) || (item == Blocks.COBWEB.asItem() && settingMode.getValue() == Mode.WEB) || (item instanceof BlockItem && flag);
    }

    public boolean doPlace(BlockPos place) {
        boolean state = false;

        for (Direction faces : Direction.values()) {
            final BlockPos offset = place.offset(faces);
            final Block block = mc.level.getBlockState(offset).getBlock();

            if (block != Blocks.AIR) {
                final Direction facing = faces.getOpposite();
                final Vec3 hit = PositionUtil.calculateHitPlace(offset, facing);

                // I removed the facing, maybe it makes the place slow...?
                float facingX = 0.5f;
                float facingY = 0.5f;
                float facingZ = 0.5f;

                boolean flagSneak = BlockUtil.BLACK_LIST.contains(block);

                if (!this.withOffhand) {
                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(this.blockSlot));
                }

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SNEAKING));
                }

                float[] rotates = RotationUtil.getPlaceRotation(hit);

                // Send task!
                if ((settingRotate.getValue() == Rotation.REL || settingRotate.getValue() == Rotation.LEGIT) || (this.counter.getCount(place) == null && settingRotate.getValue() == Rotation.SEND)) {
                    RotationManager.task(settingRotate.getValue(), rotates);
                }

                InteractionHand hand = this.withOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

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
                    mc.player.connection.send(new ServerboundSetCarriedItemPacket(ISLClass.mc.player.inventory.currentItem));

                    if (mc.player.isUsingItem() && mc.player.getActiveHand() == InteractionHand.MAIN_HAND) {
                        mc.player.resetActiveHand();
                    }
                }

                state = true;

                break;
            }
        }

        return state;
    }
}
