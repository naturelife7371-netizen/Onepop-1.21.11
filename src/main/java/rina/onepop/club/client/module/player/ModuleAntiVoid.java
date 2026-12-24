package rina.onepop.club.client.module.player;

/**
 * @author SrRina
 * @since 04/10/2021 at 22:35
 **/

import me.rina.turok.util.TurokTick;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.api.util.entity.PlayerUtil;
import rina.onepop.club.api.util.math.PositionUtil;
import rina.onepop.club.api.util.math.RotationUtil;
import rina.onepop.club.api.util.world.BlockUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.network.PacketEvent;
import rina.onepop.club.client.manager.network.Rotation;
import rina.onepop.club.client.manager.network.RotationManager;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

@Registry(name = "Anti-Void", tag = "AntiVoid", description = "Prevents fall from void.", category = ModuleCategory.PLAYER)
public class ModuleAntiVoid extends Module {
    // Misc.
    public static ValueBoolean settingPacket = new ValueBoolean("Packet", "Packet", "Packet mode for anti-void module.", false);
    public static ValueBoolean settingFill = new ValueBoolean("Fill", "Fill", "Fills the void.", false);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Delay for fill.", 250, 0, 1000);

    private boolean wasInVoid;
    private final TurokTick stamp = new TurokTick();

    @Override
    public void onSetting() {
        settingDelay.setEnabled(settingFill.getValue());
    }

    @Listener
    public void onSendPacket(PacketEvent.Send event) {
        if (this.wasInVoid && settingPacket.getValue() && mc.player != null && event.getPacket() instanceof ServerboundMovePlayerPacket) {
            event.setCanceled(true);
        }
    }

    @Listener
    public void onTickEvent(RunTickEvent event) {
        if (NullUtil.isPlayerWorld()) {
            return;
        }

        final BlockPos position = PlayerUtil.getBlockPos();

        if (mc.player.getY() <= 1f && BlockUtil.isAir(position.down())) {
            mc.player.setVelocity(0, 0, 0);
            mc.player.fallDistance = 0f;

            if (settingFill.getValue() && this.stamp.isPassedMS(settingDelay.getValue().floatValue())) {
                int uuv = mc.player.getOffhandItem().getItem() instanceof BlockItem ? -99 : this.findFirstBlock();

                if (uuv != -1 && BlockUtil.isPlaceableExcludingBlackList(position.down()) && !this.wasInVoid) {
                    final Hand hand = uuv == -99 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                    final Direction facing = BlockUtil.getPlaceableFacing(position);

                    final BlockPos offset = position.offset(facing.getOpposite()).down();

                    if (hand == InteractionHand.MAIN_HAND) {
                        mc.player.connection.send(new ServerboundSetCarriedItemPacket(uuv));
                    }

                    boolean flag = false;

                    if (BlockUtil.BLACK_LIST.contains(BlockUtil.getBlock(offset))) {
                        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.PRESS_SHIFT_KEY));

                        flag = true;
                    }

                    RotationManager.task(Rotation.REL, RotationUtil.getPlaceRotation(PositionUtil.calculateHitPlace(offset, facing)));

                    mc.player.connection.send(new ServerboundUseItemOnPacket(position.offset(facing.getOpposite()).down(), facing, hand, 0.5f, 0.5f, 0.5f));

                    if (flag) {
                        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.RELEASE_SHIFT_KEY));
                    }

                    if (hand == InteractionHand.MAIN_HAND) {
                        mc.player.connection.send(new ServerboundSetCarriedItemPacket(mc.player.getInventory().selected));
                    }

                    this.wasInVoid = true;
                }

                if (!this.wasInVoid && !settingFill.getValue()) {
                    this.wasInVoid = true;
                }
            }
        } else {
            if (this.wasInVoid) {
                this.wasInVoid = false;
            }

            this.stamp.reset();
        }
    }

    public int findFirstBlock() {
        int slot = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.player.getInventory().getItem(i);

            if (itemStack.getItem() instanceof BlockItem) {
                slot = i;

                break;
            }
        }

        return slot;
    }
}
