package rina.onepop.club.client.module.combat.burrow;

import me.rina.turok.util.TurokTick;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueEnum;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.item.SlotUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import java.util.ArrayList;
import java.util.List;

/**
 * @author SrRina
 * @since 04/05/2021 at 18:13
 **/
@Registry(name = "Burrow", tag = "Burrow", description = "Self place block!", category = ModuleCategory.COMBAT)
public class ModuleBurrow extends Module {
    public static ModuleBurrow INSTANCE;

    /* Misc. */
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Modes for burrow.", Mode.TP);
    public static ValueEnum settingRotation = new ValueEnum("Rotation", "Rotation", "Modes for rotations.", Rotation.REL);
    public static ValueBoolean settingEnchest = new ValueBoolean("Enchest", "Enchest", "Also uses enchest to place block.", false);
    public static ValueBoolean settingSneak = new ValueBoolean("Sneak", "Sneak", "Sneak...?", true);
    public static ValueNumber settingTimeOut = new ValueNumber("Time Out",  "TimeOut", "Time out for stop possibles packets problems.", 3, 1, 10);

    /* Strict. */
    public static ValueNumber settingTaskSize = new ValueNumber("Task Size", "TaskSize", "Size limit for spoof player.", 50, 10, 250);

    /* Rubberband. */
    public static ValueBoolean settingExtraRubberband = new ValueBoolean("Extra Rubberband", "ExtraRubberband", "Apply extra rubberband for preserve fall!", true);
    public static ValueNumber settingRubberbandAmount = new ValueNumber("Rubberband Amount", "RubberbandAmount", "Rubberband amount!", 5f, -5f, 5f);

    public static final double JUMP_INCREASE_1 = 0.41999998688698;
    public static final double JUMP_INCREASE_2 = 0.7531999805211997;
    public static final double JUMP_INCREASE_3 = 1.00133597911214;
    public static final double JUMP_INCREASE_4 = 1.16610926093821;

    public static final Item OBSIDIAN_BLOCK = Blocks.OBSIDIAN.asItem();
    public static final Item ENCHEST_BLOCK = Blocks.ENDER_CHEST.asItem();

    private final TurokTick timeOut = new TurokTick();

    private boolean withOffhand;
    private int blockSlot;

    private final List<BlockPos> blockList = new ArrayList<>();
    private boolean reachedTask;

    public ModuleBurrow() {
        INSTANCE = this;
    }

    @Override
    public void onSetting() {
        settingTaskSize.setEnabled(settingMode.getValue() == Mode.STRICT);
        settingRubberbandAmount.setEnabled(settingExtraRubberband.getValue());
    }

    @Override
    public void onEnable() {
        this.blockList.clear();
        this.reachedTask = false;
        this.timeOut.reset();
    }

    @Override
    public void onDisable() {
        this.blockList.clear();
        this.reachedTask = false;
        this.timeOut.reset();
    }

    @Listener
    public void onTick(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        // :)
        final int uuv = this.findFirstBlock();

        this.blockSlot = uuv;
        this.withOffhand = uuv == 999;

        if (this.blockSlot == -1 || this.timeOut.isPassedSI(settingTimeOut.getValue().intValue())) {
            this.setDisabled();

            return;
        }

        final BlockPos offset = new BlockPos(Math.floor(mc.player.getX()), Math.floor(mc.player.getY() + 0.3f), Math.floor(mc.player.getZ()));

        if (BlockUtil.getBlock(offset) != Blocks.AIR) {
            this.setDisabled();

            return;
        }

        if (settingMode.getValue() == Mode.TP) {
            this.setSneak();
            this.doPacket();
            this.doPlace(offset);
            this.doRubberband();
            this.unsetSneak();
        } else if (settingMode.getValue() == Mode.JUMP) {
            if (mc.player.onGround()) {
                mc.player.jump();
            }

            if (mc.player.fallDistance > 0.0f) {
                this.setSneak();
                this.doPlace(offset.below());
                this.doRubberband();
                this.unsetSneak();
            }
        } else {
            if (!this.reachedTask) {
                this.reachedTask = true;
            } else {
                this.setSneak();
                this.doPlace(offset.below());

                if (mc.player.onGround()) {
                    mc.player.jump();
                }

                if (mc.player.fallDistance > 0f) {
                    this.doRubberband();
                    this.unsetSneak();
                }
            }
        }
    }

    public void doPacket() {
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + JUMP_INCREASE_1, mc.player.getZ(), true));
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + JUMP_INCREASE_2, mc.player.getZ(), true));
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + JUMP_INCREASE_3, mc.player.getZ(), true));
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + JUMP_INCREASE_4, mc.player.getZ(), true));
    }

    public void doRubberband() {
        if (settingExtraRubberband.getValue()) {
            mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + settingRubberbandAmount.getValue().floatValue(), mc.player.getZ(), true));
        }
    }

    public void setSneak() {
        if (settingSneak.getValue()) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SNEAKING));
        }
    }

    public void unsetSneak() {
        if (settingSneak.getValue()) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SNEAKING));
        }
    }

    public void doPlace(BlockPos place) {
        if (place == null) {
            return;
        }

        for (Direction faces : Direction.values()) {
            final BlockPos offset = place.offset(faces);
            final Block block = mc.level.getBlockState(offset).getBlock();

            if (block != Blocks.AIR) {
                Direction facing = faces.getOpposite();
                Vec3 hit = PositionUtil.calculateHitPlace(offset, facing);

                float facingX = 0.5f;
                float facingY = 0.5f;
                float facingZ = 0.5f;

                boolean flagSneak = BlockUtil.BLACK_LIST.contains(block);

                float[] rotates = RotationUtil.getPlaceRotation(hit);

                if (!this.withOffhand) {
                    SlotUtil.setServerCurrentItem(this.blockSlot);
                }

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SNEAKING));
                }

                // Send packet!
                RotationManager.task(settingRotation.getValue(), rotates);

                final InteractionHand hand = this.withOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

                mc.player.connection.send(new ServerboundUseItemOnPacket(hand, new BlockHitResult(new Vec3(offset.getX() + facingX, offset.getY() + facingY, offset.getZ() + facingZ), facing, offset, false), 0));
                mc.player.connection.send(new ServerboundSwingPacket(hand));

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SNEAKING));
                }

                SlotUtil.setServerCurrentItem(mc.player.inventory.currentItem);

                break;
            }
        }
    }

    public int findFirstBlock() {
        final Item itemOffhand = mc.player.getOffhandItem().getItem();

        if (itemOffhand == OBSIDIAN_BLOCK || (itemOffhand == ENCHEST_BLOCK && settingEnchest.getValue())) {
            return 999;
        }

        for (int i = 0; i < 9; i++) {
            final Item items = mc.player.inventory.getStackInSlot(i).getItem();

            if (items == OBSIDIAN_BLOCK || (items == ENCHEST_BLOCK && settingEnchest.getValue())) {
                return i;
            }
        }

        return -1;
    }
}
