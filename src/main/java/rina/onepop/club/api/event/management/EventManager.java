package rina.onepop.club.api.event.management;

import net.minecraft.client.Minecraft;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.client.event.client.ClientTickEvent;

public class EventManager {
    public void onClientTick(ClientTickEvent event) {}
    public void onRender2D(Object event) {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) return;
        try {
            Onepop.getPomeloEventManager().dispatchEvent(new ClientTickEvent());
        } catch (Throwable ignored) {}
        try { Onepop.getSpammerManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getTrackerManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getPlayerServerManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getHoleManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getRotationManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getBlockManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getBreakManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getHotBarManager().onUpdateAll(); } catch (Throwable ignored) {}
        try { Onepop.getNotificationManager().onUpdateAll(); } catch (Throwable ignored) {}

        for (Module modules : Onepop.getModuleManager().getModuleList()) {
            try {
                modules.onSync();
                modules.onSetting();
                if (modules.isEnabled()) {
                    try {
                        java.lang.reflect.Method m = modules.getClass().getMethod("onUpdate");
                        m.invoke(modules);
                    } catch (NoSuchMethodException ignored) {
                    } catch (Throwable ignored) {}
                    try {
                        java.lang.reflect.Method m = modules.getClass().getMethod("onTick");
                        m.invoke(modules);
                    } catch (NoSuchMethodException ignored) {
                    } catch (Throwable ignored) {}
                }
            } catch (Throwable ignored) {}
        }
    }
}
