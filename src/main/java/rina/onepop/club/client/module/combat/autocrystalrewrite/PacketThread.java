package rina.onepop.club.client.module.combat.autocrystalrewrite;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionHand;

/**
 * @author SrRina
 * @since 07/05/2022 at 13:00
 **/
public class PacketThread extends Thread {
    private int entityId;

    public PacketThread(int entityId) {
        this.getId() = entityId;
    }

    @Override
    public void run() {
        ServerboundInteractPacket packet = new ServerboundInteractPacket();

        packet.getId() = this.getId();
        packet.action = ServerboundInteractPacket.Action.ATTACK;

        Minecraft.getInstance().player.connection.send(packet);
    }
}
