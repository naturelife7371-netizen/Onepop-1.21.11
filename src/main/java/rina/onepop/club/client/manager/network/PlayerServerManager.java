package rina.onepop.club.client.manager.network;
import rina.onepop.club.api.manager.Manager;
import net.minecraft.client.multiplayer.PlayerInfo;
import java.util.*;
public class PlayerServerManager extends Manager {
    public static PlayerServerManager INSTANCE;
    public PlayerServerManager(){ super("PlayerServer","Player server manager"); INSTANCE=this; }
    public List<PlayerInfo> getList() { return Collections.emptyList(); }
    public java.util.Map<String, PlayerInfo> getPlayerList() { return Collections.emptyMap(); }
}
