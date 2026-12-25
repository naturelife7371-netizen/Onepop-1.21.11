package rina.onepop.club.client.module.player;

import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.module.impl.ModuleCategory;
import rina.onepop.club.api.module.registry.Registry;
import rina.onepop.club.client.event.network.PacketEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

import rina.onepop.club.client.event.client.RunTickEvent;
@Registry(name = "Portal God Mode", tag = "PortalGodMode", description = "Cancel confirm teleport from client side.", category = ModuleCategory.PLAYER)
public class ModulePortalGodMode extends Module {

    public ModulePortalGodMode() {}

    public void onUpdate() {
        this.status("Active");
    }

    @Listener
    public void onReceivePacket(PacketEvent.Receive event) {
        if (event.getPacket() instanceof ServerboundAcceptTeleportationPacket) {
            event.setCanceled(true);
        }
    }

    @Listener
    public void onSendPacket(PacketEvent.Send event) {
        if (event.getPacket() instanceof ServerboundAcceptTeleportationPacket) {
            event.setCanceled(true);
        }
    }


    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }
}
