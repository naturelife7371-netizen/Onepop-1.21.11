package rina.onepop.club.client.manager.network;

import me.rina.turok.util.TurokTick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import rina.onepop.club.Onepop;
import rina.onepop.club.api.event.impl.EventStage;
import rina.onepop.club.api.manager.Manager;
import rina.onepop.club.api.util.client.NullUtil;
import rina.onepop.club.client.event.network.StateServerPlayerEvent;

import java.util.ArrayList;

/**
 * @author SrRina
 * @since 19/02/2021 at 11:51
 **/
public class PlayerServerManager extends Manager {
    public static PlayerServerManager INSTANCE;

    private ArrayList<PlayerInfo> onlineList;
    private String lastServer;

    private final TurokTick cooldownConnection = new TurokTick();

    public PlayerServerManager() {
        super("Player Server", "An manager with all players online on server.");

        INSTANCE = this;

        this.onlineList = new ArrayList<>();
    }

    public void setOnlineList(ArrayList<PlayerInfo> onlineList) {
        this.onlineList = onlineList;
    }

    public ArrayList<PlayerInfo> getOnlineList() {
        return onlineList;
    }

    public static PlayerInfo get(String name) {
        for (PlayerInfo playersInfo : INSTANCE.getOnlineList()) {
            if (playersInfo == null) {
                continue;
            }

            if (playersInfo.getProfile().getName().equalsIgnoreCase(name)) {
                return playersInfo;
            }
        }

        return null;
    }

    public static boolean isOnline() {
        final Minecraft mc = Onepop.getMinecraft();
        return mc.getConnection() != null;
    }

    @Override
    public void onUpdateAll() {
        if ((NullUtil.isWorld() && mc.getCurrentServer() == null) || mc.getCurrentServer() == null || (NullUtil.isPlayer() || mc.getConnection() == null || mc.getConnection().getOnlinePlayers() == null)) {
            this.lastServer = null;
            this.cooldownConnection.reset();
            return;
        }

        if (this.cooldownConnection.isPassedMS(2000)) {
            this.lastServer = mc.getCurrentServer().ip;

            for (PlayerInfo players : mc.getConnection().getOnlinePlayers()) {
                if (!this.onlineList.contains(players)) {
                    final StateServerPlayerEvent event = new StateServerPlayerEvent(EventStage.PRE, players);
                    Onepop.getPomeloEventManager().dispatchEvent(event);
                    this.onlineList.add(players);
                }
            }

            for (PlayerInfo players : new ArrayList<>(this.onlineList)) {
                if (!mc.getConnection().getOnlinePlayers().contains(players) && this.onlineList.contains(players)) {
                    final StateServerPlayerEvent event = new StateServerPlayerEvent(EventStage.POST, players);
                    Onepop.getPomeloEventManager().dispatchEvent(event);
                    this.onlineList.remove(players);
                }
            }
        } else {
            this.onlineList.addAll(mc.getConnection().getOnlinePlayers());
        }
    }
}
