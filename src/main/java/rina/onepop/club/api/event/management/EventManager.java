package rina.onepop.club.api.event.management;

import net.minecraft.client.Minecraft;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.event.Event;
import rina.onepop.club.api.event.impl.EventStage;
import rina.onepop.club.client.event.client.ClientTickEvent;
import rina.onepop.club.client.event.client.RunTickEvent;
import rina.onepop.club.client.event.render.Render2DEvent;
import rina.onepop.club.client.module.client.ModuleHUD;
import rina.onepop.club.client.module.render.ModuleNoRender;

public class EventManager {
    public void onClientTick(ClientTickEvent event) {}
    public void onRender2D(Render2DEvent event) {
        if (Minecraft.getInstance().options.hideGui) return;
        Onepop.getPomeloEventManager().dispatchEvent(event);
    }
}
