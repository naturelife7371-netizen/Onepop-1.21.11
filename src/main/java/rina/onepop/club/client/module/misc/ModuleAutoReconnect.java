package rina.onepop.club.client.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import rina.onepop.club.api.module.Module;
import rina.onepop.club.api.setting.value.ValueNumber;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.client.RunTickEvent;
import team.stiff.pomelo.impl.annotated.handler.annotation.Listener;

/**
 * @author SrRina
 * @since 15/05/2021 at 17:17
 **/
public class ModuleAutoReconnect extends Module {
    /* Misc. */
    public static ValueNumber settingDelay = new ValueNumber("Delay", "Delay", "Seconds before reconnecting.", 5, 0, 30);

    private ServerData lastServer;
    private long reconnectAt = -1L;

    @Listener
    public void onTick(RunTickEvent event) {
        this.onUpdate();
    }

    public void onUpdate() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;

        // track last server
        try {
            if (mc.getCurrentServer() != null) {
                lastServer = mc.getCurrentServer();
            }
        } catch (Throwable ignored) {
        }

        Screen screen = mc.screen;
        if (screen instanceof DisconnectedScreen) {
            if (lastServer == null) return;
            if (reconnectAt < 0) {
                reconnectAt = System.currentTimeMillis() + (long) (settingDelay.getValue().floatValue() * 1000f);
                this.status("Waiting");
            }

            long left = reconnectAt - System.currentTimeMillis();
            if (left > 0) {
                this.status(String.format("%.1fs", left / 1000.0f));
                return;
            }

            try {
                reconnectAt = -1L;
                ServerData server = lastServer;
                this.status("Connecting");
                connect(mc, server);
            } catch (Throwable t) {
                this.status("Failed");
                reconnectAt = System.currentTimeMillis() + 3000L;
            }
        } else {
            reconnectAt = -1L;
            if (!NullUtil.isPlayerWorld()) {
                // keep status calm
            }
        }
    }

    private void connect(Minecraft mc, ServerData server) {
        try {
            // Try common 1.21.x signature via reflection to avoid hard compile dependency on TransferState
            for (java.lang.reflect.Method m : net.minecraft.client.gui.screens.ConnectScreen.class.getMethods()) {
                if (!m.getName().equals("startConnecting")) continue;
                Class<?>[] p = m.getParameterTypes();
                Object[] args = new Object[p.length];
                boolean ok = true;
                for (int i = 0; i < p.length; i++) {
                    Class<?> type = p[i];
                    if (type.isAssignableFrom(Screen.class)) args[i] = mc.screen;
                    else if (type.isAssignableFrom(Minecraft.class)) args[i] = mc;
                    else if (type.isAssignableFrom(ServerAddress.class)) args[i] = ServerAddress.parseString(server.ip);
                    else if (type.isAssignableFrom(ServerData.class)) args[i] = server;
                    else if (type == boolean.class || type == Boolean.class) args[i] = Boolean.FALSE;
                    else if (type.isEnum()) args[i] = null; // best effort
                    else args[i] = null;
                }
                if (!ok) continue;
                try {
                    m.invoke(null, args);
                    return;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
