package rina.onepop.club.client.module.combat.selfweb;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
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
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.EntityUtil;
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
 * @since 22/05/2021 at 02:44
 **/
@Registry(name = "Self Web", tag = "SelfWeb", description = "Self places web.", category = ModuleCategory.COMBAT)
public class ModuleSelfWeb extends Module {
    /* Misc. */
    public static ValueBoolean settingAntiNaked = new ValueBoolean("Anti-Naked", "AntiNaked", "Anti naked option to smart mode.", true);
    public static ValueBoolean settingRenderSwing = new ValueBoolean("Render Swing", "RenderSwing", "Render swing.", false);
    public static ValueBoolean settingDisableAfter = new ValueBoolean("Disable After", "DisableAfter", "Disable after places web.", true);
    public static ValueBoolean settingOffhand = new ValueBoolean("Offhand", "Offhand", "Checks offhand.", true);
    public static ValueBoolean settingNoForceRotate = new ValueBoolean("No Force Rotate", "NoForceRotate", "Prevents rotation from server.", false);
    public static ValueNumber settingMinimumRange = new ValueNumber("Minimum Range", "MinimumRange", "Minimum range for self webs.", 1f, 0.5f, 4f);
    public static ValueEnum settingMode = new ValueEnum("Mode", "Mode", "Modes for webs logic.", Mode.SMART);
    public static ValueEnum settingRotate = new ValueEnum("Rotate", "Rotate", "Modes for rotates.", Rotation.SEND);

    private static final Item WEB = Blocks.COBWEB.asItem();

    private Player targetPlayer;
    private boolean placed;

    private boolean withOffhand;
    private int webSlot;

    @Override
    public void onSetting() {
        settingAntiNaked.setEnabled(settingMode.getValue() == Mode.SMART);
        settingMinimumRange.setEnabled(settingMode.getValue() == Mode.SMART);
    }

    @Override
    public void onEnable() {
        this.targetPlayer = null;
    }

    @Override
    public void onDisable() {
        this.targetPlayer = null;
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

        this.webSlot = SlotUtil.findItemSlotFromHotBar(WEB);
        this.withOffhand = ISLClass.mc.player.getOffhandItem().getItem() == WEB && settingOffhand.getValue();

        if ((this.webSlot == -1 && !this.withOffhand)) {
            this.setDisabled();

            return;
        }

        if (!ISLClass.mc.player.onGround()) {
            return;
        }

        if (settingMode.getValue() == Mode.SMART) {
            this.targetPlayer = EntityUtil.getTarget(4f, false, settingAntiNaked.getValue());
        }

        this.placed = false;

        switch ((Mode) settingMode.getValue()) {
            case SMART: {
                if (this.targetPlayer != null && Onepop.getBlockManager().getPlayerSurroundBlockList().isEmpty() && EntityUtil.distanceTo(this.targetPlayer) < settingMinimumRange.getValue().floatValue()) {
                    this.placed = this.doPlace(PlayerUtil.getBlockPos());

                    if (this.placed && settingDisableAfter.getValue()) {
                        this.setDisabled();
                    }
                }

                break;
            }

            case TOGGLE: {
                this.placed = this.doPlace(PlayerUtil.getBlockPos());

                if (this.placed && settingDisableAfter.getValue()) {
                    this.setDisabled();
                }

                break;
            }
        }
    }

    public boolean doPlace(BlockPos place) {
        boolean state = false;

        for (Direction faces : Direction.values()) {
            final BlockPos offset = place.offset(faces);
            final Block block = ISLClass.mc.level.getBlockState(offset).getBlock();

            if (block != Blocks.AIR) {
                final Direction facing = faces.getOpposite();
                final Vec3 hit = PositionUtil.calculateHitPlace(offset, facing);

                // I removed the facing, maybe it makes the place slow...?
                float facingX = 0.5f;
                float facingY = 0.5f;
                float facingZ = 0.5f;

                boolean flagSneak = BlockUtil.BLACK_LIST.contains(block);

                if (!this.withOffhand) {
                    ISLClass.mc.player.connection.send(new ServerboundSetCarriedItemPacket(this.webSlot));
                }

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SNEAKING));
                }

                float[] rotates = RotationUtil.getPlaceRotation(hit);

                // Send task!
                if (settingRotate.getValue() != Rotation.NONE) {
                    RotationManager.task(settingRotate.getValue(), rotates);
                }

                InteractionHand hand = this.withOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;

                ISLClass.mc.player.connection.send(new ServerboundUseItemOnPacket(hand, new BlockHitResult(new Vec3(offset.getX() + facingX, offset.getY() + facingY, offset.getZ() + facingZ), facing, offset, false), 0));

                if (settingRenderSwing.getValue()) {
                    ISLClass.mc.player.swing(hand);
                } else {
                    ISLClass.mc.player.connection.send(new ServerboundSwingPacket(hand));
                }

                if (flagSneak) {
                    mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SNEAKING));
                }

                if (!this.withOffhand) {
                    ISLClass.mc.player.connection.send(new ServerboundSetCarriedItemPacket(ISLClass.mc.player.inventory.currentItem));
                }

                state = true;

                break;
            }
        }

        return state;
    }
}
