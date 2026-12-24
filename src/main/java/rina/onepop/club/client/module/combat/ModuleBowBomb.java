package rina.onepop.club.client.module.combat;

import me.rina.turok.util.TurokTick;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.world.InteractionHand;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.api.setting.value.ValueBoolean;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author BowMcBomb
 * @since 09/10/2021 at 17:43
 **/
@Registry(name = "Bow Bomb", tag = "BowBomb", description = "Spam bow.", category = ModuleCategory.COMBAT)
public class ModuleBowBomb extends Module {
    // Misc.
    public static ValueBoolean settingStrict = new ValueBoolean("Strict", "Strict", "Strict packet.", false);
    public static ValueNumber settingPackets = new ValueNumber("Packets", "Packets", "Amount of packets to send.", 5, 1, 50);
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Delay.", 5f, 0.1f, 10f);

    private final TurokTick delay = new TurokTick();

    @Listener
    public void onSendPacket(PacketEvent.Send event) {
        if (event.getPacket() instanceof ServerboundPlayerActionPacket) {
            ServerboundPlayerActionPacket packet = (ServerboundPlayerActionPacket) event.getPacket();

            if (packet.getAction() == ServerboundPlayerActionPacket.Action.RELEASE_USE_ITEM) {
                ItemStack handStack = mc.player.getItemInHand(InteractionHand.MAIN_HAND);

                if (!handStack.isEmpty() && handStack.getItem() instanceof BowItem) {
                    if (this.delay.isPassedMS(settingDelay.getValue().floatValue() * 1000f)) {
                        this.delay.reset();

                        mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));

                        for (int i = 0; i < settingPackets.getValue().intValue(); ++i) {
                            if (settingStrict.getValue()) {
                                mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + 1e-10, mc.player.getZ(), false));
                                mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() - 1e-10, mc.player.getZ(), true));
                            } else {
                                mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() - 1e-10, mc.player.getZ(), true));
                                mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(mc.player.getX(), mc.player.getY() + 1e-10, mc.player.getZ(), false));
                            }
                        }
                    }
                }
            }
        }
    }
}
